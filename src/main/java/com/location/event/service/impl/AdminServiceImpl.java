package com.location.event.service.impl;

import com.location.event.entity.*;
import com.location.event.repository.ProductRepository;
import com.location.event.repository.UserRepository;
import com.location.event.repository.ReservationRepository;
import com.location.event.service.AdminService;
import com.location.event.service.EmailService;
import com.location.event.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Override
    public long getTotalProducts() {
        return productRepository.count();
    }

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long getTotalReservations() {
        return reservationRepository.count();
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Product getProduct(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCase(query);
    }

    @Override
    public List<User> searchUsers(String query) {
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    @Override
    @Transactional
    public void updateReservationStatus(Long id, String status) {
        Reservation reservation = reservationRepository.findById(id).orElse(null);
        if (reservation == null) return;
        
        Reservation.ReservationStatus oldStatus = reservation.getStatus();
        Reservation.ReservationStatus newStatus = Reservation.ReservationStatus.valueOf(status);
        
        if (oldStatus == newStatus) return;
        
        Product product = reservation.getProduct();
        User user = reservation.getUser();
        
        if (newStatus == Reservation.ReservationStatus.PAID) {
            if (user != null) {
                notificationService.create(user, "Paiement confirmé", "Votre paiement pour " + (product != null ? product.getName() : "votre réservation") + " a été confirmé.", "PAYMENT");
                emailService.sendReservationPaid(user.getEmail(), user.getName(), product != null ? product.getName() : "", reservation.getTotalPrice());
            }
        } else if (newStatus == Reservation.ReservationStatus.CANCELLED) {
            if ((oldStatus == Reservation.ReservationStatus.PAID || oldStatus == Reservation.ReservationStatus.PENDING) && product != null && reservation.getQuantity() != null) {
                product.releaseStock(reservation.getQuantity());
                productRepository.save(product);
            }
            if (user != null) {
                notificationService.create(user, "Réservation annulée", "Votre réservation pour " + (product != null ? product.getName() : "") + " a été annulée par l'administrateur.", "CANCELLATION");
                emailService.sendReservationCancelled(user.getEmail(), user.getName(), product != null ? product.getName() : "");
            }
        } else if (newStatus == Reservation.ReservationStatus.RETURNED) {
            if ((oldStatus == Reservation.ReservationStatus.PAID || oldStatus == Reservation.ReservationStatus.PENDING) && product != null && reservation.getQuantity() != null) {
                product.releaseStock(reservation.getQuantity());
                productRepository.save(product);
            }
            if (user != null) {
                notificationService.create(user, "Produit retourné", "Merci ! Nous avons bien reçu le retour de " + (product != null ? product.getName() : ""), "RETURN");
                emailService.sendReservationReturned(user.getEmail(), user.getName(), product != null ? product.getName() : "");
                emailService.sendFeedbackRequest(user.getEmail(), user.getName(), id);
            }
        } else if (newStatus == Reservation.ReservationStatus.PENDING) {
            if (oldStatus == Reservation.ReservationStatus.PAID && product != null && reservation.getQuantity() != null) {
                product.releaseStock(reservation.getQuantity());
                productRepository.save(product);
            }
        }
        
        reservation.setStatus(newStatus);
        reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getReservationsByStatus(String status) {
        return reservationRepository.findByStatus(Reservation.ReservationStatus.valueOf(status));
    }

    @Override
    public double getTotalRevenue() {
        return reservationRepository.findAll().stream()
                .filter(r -> r.getStatus() == Reservation.ReservationStatus.PAID
                          || r.getStatus() == Reservation.ReservationStatus.RETURNED)
                .mapToDouble(r -> r.getTotalPrice() != null ? r.getTotalPrice() : 0)
                .sum();
    }

    @Override
    public double getMonthlyRevenue() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        return reservationRepository.findAll().stream()
                .filter(r -> r.getStatus() == Reservation.ReservationStatus.PAID
                          || r.getStatus() == Reservation.ReservationStatus.RETURNED)
                .filter(r -> r.getStartDate() != null && !r.getStartDate().isBefore(startOfMonth))
                .mapToDouble(r -> r.getTotalPrice() != null ? r.getTotalPrice() : 0)
                .sum();
    }

    @Override
    public double getTodayRevenue() {
        LocalDate today = LocalDate.now();
        return reservationRepository.findAll().stream()
                .filter(r -> r.getStatus() == Reservation.ReservationStatus.PAID
                          || r.getStatus() == Reservation.ReservationStatus.RETURNED)
                .filter(r -> r.getStartDate() != null && r.getStartDate().equals(today))
                .mapToDouble(r -> r.getTotalPrice() != null ? r.getTotalPrice() : 0)
                .sum();
    }
}
