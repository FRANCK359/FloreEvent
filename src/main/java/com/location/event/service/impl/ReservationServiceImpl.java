package com.location.event.service.impl;

import com.location.event.entity.*;
import com.location.event.repository.ProductRepository;
import com.location.event.repository.ReservationRepository;
import com.location.event.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    private final ReentrantLock globalLock = new ReentrantLock();

    @Override
    @Transactional
    public Reservation save(Reservation reservation) {
        return saveInternal(reservation, false, false);
    }
    
    @Override
    @Transactional
    public Reservation saveWithNotification(Reservation reservation, boolean sendNotification) {
        return saveInternal(reservation, sendNotification, false);
    }
    
    private Reservation saveInternal(Reservation reservation, boolean sendNotification, boolean skipStockCheck) {
        if (reservation.getId() == null) {
            if (reservation.getProduct() == null || reservation.getProduct().getId() == null) {
                throw new RuntimeException("Produit non spécifié");
            }
            
            if (reservation.getUser() != null && Boolean.TRUE.equals(reservation.getUser().getBlocked())) {
                throw new RuntimeException("Votre compte est bloqué. Veuillez contacter l'administrateur.");
            }
            
            Long productId = reservation.getProduct().getId();
            Integer requestedQty = reservation.getQuantity();
            if (requestedQty == null || requestedQty <= 0) {
                throw new RuntimeException("Veuillez sélectionner une quantité");
            }
            
            globalLock.lock();
            try {
                var product = productRepository.findByIdWithLock(productId)
                        .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
                
                if (!skipStockCheck && !product.hasStock(requestedQty)) {
                    int available = product.getAvailableQuantity();
                    throw new RuntimeException("Quantité insuffisante en stock (" + available + " disponibles), veuillez choisir une autre quantité ou un autre produit");
                }
                
                reservation.setProduct(product);
                
                if (reservation.getStatus() == null) {
                    reservation.setStatus(Reservation.ReservationStatus.PENDING);
                }
                
                long days = ChronoUnit.DAYS.between(
                        reservation.getStartDate(),
                        reservation.getEndDate()
                );
                if (days <= 0) {
                    throw new RuntimeException("La date de fin doit être après la date de début");
                }
                
                reservation.setTotalDays(days);
                reservation.setUnitPrice(product.getDisplayPrice() != null ? product.getDisplayPrice() : product.getPrice());
                reservation.calculatePrice();
                
                product.reserveStock(requestedQty);
                productRepository.save(product);
                
             log.info("RÉSERVATION - product={}, qty={}, unitPrice={}, days={}, delivery={}, deliveryFee={}", 
                        product.getName(), reservation.getQuantity(), reservation.getUnitPrice(), days, 
                        reservation.getDelivery(), reservation.getDeliveryFee());
                log.info("RÉSERVATION - totalPrice={}, stock réservé={}", reservation.getTotalPrice(), requestedQty);
                
                Reservation saved = reservationRepository.save(reservation);
                
                if (sendNotification) {
                    String statusMsg = saved.getStatus() == Reservation.ReservationStatus.PAID 
                        ? "Votre réservation pour " + product.getName() + " a été confirmée."
                        : "Votre réservation pour " + product.getName() + " a été enregistrée. En attente de paiement au retrait.";
                    
                    notificationService.create(
                        saved.getUser(),
                        saved.getStatus() == Reservation.ReservationStatus.PAID ? "Réservation confirmée" : "Réservation créée",
                        statusMsg,
                        Notification.TYPE_RESERVATION
                    );
                    
                    emailService.sendReservationEmail(saved);
                }
                
                log.info("Réservation {} créée pour {} unité(s) du produit {} pendant {} jour(s) - Statut: {}", 
                        saved.getId(), requestedQty, product.getName(), days, saved.getStatus());
                
                return saved;
            } finally {
                globalLock.unlock();
            }
        } else {
            return reservationRepository.save(reservation);
        }
    }
    
    @Transactional
    public Reservation confirmPayment(Long reservationId) {
        globalLock.lock();
        try {
            Reservation reservation = reservationRepository.findById(reservationId)
                    .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
            
            if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
                throw new RuntimeException("La réservation n'est pas en attente");
            }
            
            reservation.setStatus(Reservation.ReservationStatus.PAID);
            Reservation saved = reservationRepository.save(reservation);
            
            Product product = reservation.getProduct();
            notificationService.create(
                saved.getUser(),
                "Paiement confirmé",
                "Votre paiement pour " + product.getName() + " a été confirmé. Votre réservation est validée!",
                Notification.TYPE_PAYMENT
            );
            
            emailService.sendReservationPaid(
                saved.getUser().getEmail(),
                saved.getUser().getName(),
                product.getName(),
                saved.getTotalPrice()
            );
            
            log.info("Paiement confirmé - Réservation {} - Statut: {}", reservationId, saved.getStatus());
            
            return saved;
        } finally {
            globalLock.unlock();
        }
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        globalLock.lock();
        try {
            Reservation reservation = reservationRepository.findById(reservationId)
                    .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
            
            if (reservation.getStatus() == Reservation.ReservationStatus.PENDING 
                || reservation.getStatus() == Reservation.ReservationStatus.PAID) {
                Product product = reservation.getProduct();
                Integer qty = reservation.getQuantity();
                product.releaseStock(qty);
                productRepository.save(product);
                log.info("Annulation - Stock libéré: {} unités", qty);
            }
            
            reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);
            
            if (reservation.getUser() != null) {
                notificationService.create(
                    reservation.getUser(),
                    "Réservation annulée",
                    "Votre réservation pour " + reservation.getProduct().getName() + " a été annulée.",
                    Notification.TYPE_CANCELLATION
                );
                
                emailService.sendReservationCancelled(
                    reservation.getUser().getEmail(),
                    reservation.getUser().getName(),
                    reservation.getProduct().getName()
                );
            }
        } finally {
            globalLock.unlock();
        }
    }

    @Transactional
    public void markAsReturned(Long reservationId) {
        globalLock.lock();
        try {
            Reservation reservation = reservationRepository.findById(reservationId)
                    .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
            
            if (reservation.getStatus() == Reservation.ReservationStatus.PAID) {
                Product product = reservation.getProduct();
                Integer qty = reservation.getQuantity();
                product.releaseStock(qty);
                productRepository.save(product);
                log.info("Retour - Stock libéré: {} unités", qty);
            }
            
            reservation.setStatus(Reservation.ReservationStatus.RETURNED);
            reservationRepository.save(reservation);
            
            if (reservation.getUser() != null) {
                notificationService.create(
                    reservation.getUser(),
                    "Produit retourné",
                    "Merci! Nous avons bien reçu le retour de " + reservation.getProduct().getName(),
                    Notification.TYPE_RETURN
                );
                
                emailService.sendReservationReturned(
                    reservation.getUser().getEmail(),
                    reservation.getUser().getName(),
                    reservation.getProduct().getName()
                );
            }
        } finally {
            globalLock.unlock();
        }
    }

    @Override
    @Transactional
    public void deleteReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        if (reservation.getStatus() != Reservation.ReservationStatus.CANCELLED 
            && reservation.getStatus() != Reservation.ReservationStatus.RETURNED) {
            throw new RuntimeException("Seules les réservations annulées ou retournées peuvent être supprimées");
        }
        
        reservationRepository.delete(reservation);
        log.info("Réservation {} supprimée", reservationId);
    }

    public boolean checkAvailability(Long productId) {
        var product = productRepository.findById(productId).orElse(null);
        if (product == null) return false;
        return product.isAvailable();
    }

    public int getAvailableQuantity(Long productId) {
        var product = productRepository.findById(productId).orElse(null);
        if (product == null) return 0;
        return product.getAvailableQuantity();
    }

    @Override
    public List<Reservation> getByUser(User user) {
        return reservationRepository.findByUser(user);
    }

    @Override
    public Reservation getById(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    @Override
    public Reservation findByUserAndProductAndDates(User user, Product product, LocalDate startDate, LocalDate endDate) {
        return reservationRepository.findByUserAndProductAndStartDateAndEndDate(user, product, startDate, endDate);
    }
}
