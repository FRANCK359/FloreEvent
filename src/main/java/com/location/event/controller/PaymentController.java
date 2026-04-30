package com.location.event.controller;

import com.location.event.entity.Reservation;
import com.location.event.service.ReservationService;
import com.location.event.service.StripeService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class PaymentController {

    private final ReservationService reservationService;
    private final StripeService stripeService;

    @GetMapping("/stripe-pay/{id}")
    public String stripePay(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);

        if (reservation == null) {
            return "redirect:/reservations";
        }

        if (reservation.getTotalPrice() == null || !Double.isFinite(reservation.getTotalPrice()) || reservation.getTotalPrice() <= 0) {
            throw new RuntimeException("Montant invalide pour le paiement");
        }

        String sessionUrl = stripeService.createCheckoutSession(reservation.getTotalPrice(), id);
        return "redirect:" + sessionUrl;
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/stripe-pay/cart")
    public String stripePayCart(HttpSession session) {
        List<Long> reservationIds = (List<Long>) session.getAttribute("pendingReservationIds");

        if (reservationIds == null || reservationIds.isEmpty()) {
            return "redirect:/reservations";
        }

        double totalAmount = 0;
        for (Long id : reservationIds) {
            Reservation reservation = reservationService.getById(id);
            if (reservation != null && reservation.getTotalPrice() != null) {
                totalAmount += reservation.getTotalPrice();
            }
        }

        if (totalAmount <= 0) {
            throw new RuntimeException("Montant total invalide pour le paiement du panier");
        }

        log.info("PAIEMENT PANIER - reservationIds={}, totalAmount={}", reservationIds, totalAmount);

        String sessionUrl = stripeService.createCartCheckoutSession(totalAmount, reservationIds);
        session.removeAttribute("pendingReservationIds");
        return "redirect:" + sessionUrl;
    }

    @GetMapping("/stripe-success")
    public String stripeSuccess(@RequestParam("session_id") String sessionId) {
        log.info("Stripe success - session_id: {}", sessionId);
        return "stripe-success";
    }

    @GetMapping("/stripe-cancel")
    public String stripeCancel() {
        return "stripe-cancel";
    }
}
