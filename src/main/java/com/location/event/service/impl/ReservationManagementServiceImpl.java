package com.location.event.service.impl;

import com.location.event.entity.Product;
import com.location.event.entity.Reservation;
import com.location.event.entity.User;
import com.location.event.repository.ReservationRepository;
import com.location.event.repository.ProductRepository;
import com.location.event.service.DeliveryService;
import com.location.event.service.EmailService;
import com.location.event.service.NotificationService;
import com.location.event.service.ReservationManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationManagementServiceImpl implements ReservationManagementService {

    private final ReservationRepository reservationRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final DeliveryService deliveryService;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional
    public void markAsPaid(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        reservation.setStatus(Reservation.ReservationStatus.PAID);
        reservationRepository.save(reservation);

        User client = reservation.getUser();
        if (client == null) {
            log.warn("User is null for reservation {}", reservationId);
            return;
        }
        
        String productName = reservation.getProduct().getName();

        notificationService.create(
            client,
            "Paiement confirmé",
            "Votre paiement pour " + productName + " a été confirmé.",
            "PAYMENT"
        );

        if (reservation.getDelivery() != null && reservation.getDelivery()) {
            notificationService.create(
                client,
                "Livraison prévue",
                "Votre commande sera livrée à l'adresse indiquée.",
                "DELIVERY"
            );
            emailService.sendDeliveryScheduled(
                client.getEmail(),
                client.getName(),
                reservation.getDeliveryAddress(),
                reservation.getStartDate().format(dateFormatter)
            );
        }

        emailService.sendReservationPaid(
            client.getEmail(),
            client.getName(),
            productName,
            reservation.getTotalPrice()
        );

        log.info("Reservation {} marked as PAID", reservationId);
    }

    @Override
    @Transactional
    public void markAsReturned(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        Product product = reservation.getProduct();
        if (product != null && reservation.getQuantity() != null
                && (reservation.getStatus() == Reservation.ReservationStatus.PAID
                    || reservation.getStatus() == Reservation.ReservationStatus.PENDING)) {
            product.releaseStock(reservation.getQuantity());
            productRepository.save(product);
        }

        reservation.setStatus(Reservation.ReservationStatus.RETURNED);
        reservationRepository.save(reservation);

        User client = reservation.getUser();
        if (client == null) {
            log.warn("User is null for reservation {}", reservationId);
            return;
        }
        
        String productName = reservation.getProduct().getName();
        
        notificationService.create(
            client,
            "Produit retourné",
            "Merci ! Nous avons bien reçu le retour de " + productName,
            "RETURN"
        );

        emailService.sendReservationReturned(
            client.getEmail(),
            client.getName(),
            productName
        );

        requestFeedback(reservationId);

        log.info("Reservation {} marked as RETURNED", reservationId);
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        Product product = reservation.getProduct();
        if (product != null && reservation.getQuantity() != null
                && (reservation.getStatus() == Reservation.ReservationStatus.PAID
                    || reservation.getStatus() == Reservation.ReservationStatus.PENDING)) {
            product.releaseStock(reservation.getQuantity());
            productRepository.save(product);
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        User client = reservation.getUser();
        if (client == null) {
            log.warn("User is null for reservation {}", reservationId);
            return;
        }
        
        String productName = reservation.getProduct().getName();

        notificationService.create(
            client,
            "Réservation annulée",
            "Votre réservation pour " + productName + " a été annulée.",
            "CANCELLATION"
        );

        emailService.sendReservationCancelled(
            client.getEmail(),
            client.getName(),
            productName
        );

        log.info("Reservation {} cancelled by client {}", reservationId, client.getName());
    }

    @Override
    @Transactional
public void requestFeedback(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        User client = reservation.getUser();
        if (client == null) {
            log.warn("User is null for reservation {}", reservationId);
            return;
        }

        notificationService.create(
            client,
            "Votre avis nous intéresse",
            "Merci pour votre location ! Cliquez pour laisser un avis.",
            "FEEDBACK"
        );

        emailService.sendFeedbackRequest(
            client.getEmail(),
            client.getName(),
            reservationId
        );

        log.info("Feedback requested for reservation {}", reservationId);
    }

    @Override
    @Transactional
    public void handleDelivery(Long reservationId, boolean delivery) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        User client = reservation.getUser();

        if (delivery) {
            if (!deliveryService.isDeliveryAvailable(client)) {
                throw new RuntimeException("Delivery not available for your location");
            }
            double fee = deliveryService.getDeliveryFee(client);
            reservation.setDelivery(true);
            reservation.setDeliveryFee(fee);
            reservation.setTotalPrice(reservation.getTotalPrice() + fee);
        } else {
            reservation.setDelivery(false);
            reservation.setDeliveryFee(0.0);
        }

        reservationRepository.save(reservation);

        log.info("Delivery option updated for reservation {}: delivery={}", reservationId, delivery);
    }
}