package com.location.event.controller;

import com.location.event.entity.Reservation;
import com.location.event.entity.User;
import com.location.event.repository.ReservationRepository;
import com.location.event.service.DeliveryService;
import com.location.event.service.EmailService;
import com.location.event.service.NotificationService;
import com.location.event.service.ReservationManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationRepository reservationRepository;
    private final ReservationManagementService reservationManagementService;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final DeliveryService deliveryService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @PostMapping("/{id}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markAsPaid(@PathVariable Long id) {
        reservationManagementService.markAsPaid(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Réservation marquée comme payée"));
    }

    @PostMapping("/{id}/mark-returned")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markAsReturned(@PathVariable Long id) {
        reservationManagementService.markAsReturned(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Réservation marquée comme retournée"));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cancelByAdmin(@PathVariable Long id) {
        reservationManagementService.cancelReservation(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Réservation annulée"));
    }

    @PostMapping("/{id}/delivery")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setDelivery(
            @PathVariable Long id,
            @RequestParam boolean delivery,
            @RequestParam(required = false) String address) {
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        if (delivery && (address == null || address.isBlank())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Adresse de livraison requise"));
        }
        
        if (delivery) {
            User client = reservation.getUser();
            if (!deliveryService.isDeliveryAvailable(client)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Livraison non disponible pour cette ville"));
            }
            double fee = deliveryService.getDeliveryFee(client);
            reservation.setDelivery(true);
            reservation.setDeliveryFee(fee);
            reservation.setDeliveryAddress(address);
            reservation.setTotalPrice(reservation.getTotalPrice() + fee);
        } else {
            reservation.setDelivery(false);
            reservation.setDeliveryFee(0.0);
            reservation.setDeliveryAddress(null);
        }
        
        reservationRepository.save(reservation);
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", delivery ? "Livraison ajoutée" : "Livraison supprimée",
                "deliveryFee", reservation.getDeliveryFee()
        ));
    }

    @PostMapping("/{id}/payment-type")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setPaymentType(
            @PathVariable Long id,
            @RequestParam String type) {
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        if ("PICKUP".equalsIgnoreCase(type)) {
            reservation.setPaymentType(Reservation.PaymentType.PICKUP);
        } else {
            reservation.setPaymentType(Reservation.PaymentType.ONLINE);
        }
        
        reservationRepository.save(reservation);
        
        return ResponseEntity.ok(Map.of("success", true, "message", "Mode de paiement mis à jour"));
    }
}