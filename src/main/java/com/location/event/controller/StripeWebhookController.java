package com.location.event.controller;

import com.location.event.entity.Reservation;
import com.location.event.service.ReservationService;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class StripeWebhookController {

    private final ReservationService reservationService;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    @PostMapping("/stripe-webhook")
    public ResponseEntity<String> handle(@RequestBody String payload,
                                         @RequestHeader("Stripe-Signature") String sigHeader) {

        try {

            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            if ("checkout.session.completed".equals(event.getType())) {

                var session = (com.stripe.model.checkout.Session) event.getDataObjectDeserializer()
                        .getObject().get();

                String reservationIdsStr = session.getMetadata().get("reservationIds");

                if (reservationIdsStr != null && !reservationIdsStr.isEmpty()) {
                    String[] ids = reservationIdsStr.split(",");
                    for (String idStr : ids) {
                        try {
                            Long reservationId = Long.parseLong(idStr.trim());
                            Reservation r = reservationService.confirmPayment(reservationId);
                            log.info("Paiement Stripe confirmé (panier) - Réservation {} - Statut: {}", reservationId, r.getStatus());
                        } catch (Exception e) {
                            log.error("Erreur confirmation paiement réservation {}: {}", idStr, e.getMessage());
                        }
                    }
                } else {
                    String reservationId = session.getMetadata().get("reservationId");
                    if (reservationId != null) {
                        try {
                            Reservation r = reservationService.confirmPayment(Long.parseLong(reservationId));
                            log.info("Paiement Stripe confirmé - Réservation {} - Statut: {}", reservationId, r.getStatus());
                        } catch (Exception e) {
                            log.error("Erreur confirmation paiement réservation {}: {}", reservationId, e.getMessage());
                        }
                    }
                }
            }

            return ResponseEntity.ok("");

        } catch (Exception e) {
            log.error("Erreur webhook Stripe: {}", e.getMessage());
            return ResponseEntity.status(400).body("");
        }
    }
}
