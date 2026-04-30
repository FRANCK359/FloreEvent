package com.location.event.service.impl;

import com.location.event.service.StripeService;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StripeServiceImpl implements StripeService {

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Override
    public String createCheckoutSession(Double amount, Long reservationId) {

        // 🔐 clé Stripe
        Stripe.apiKey = secretKey;

        try {

            SessionCreateParams params =
                    SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.PAYMENT)

                            // 🔥 URL succès avec session_id
                            .setSuccessUrl("http://localhost:8080/stripe-success?session_id={CHECKOUT_SESSION_ID}")

                            .setCancelUrl("http://localhost:8080/stripe-cancel")

                            // 🔥 Lier paiement à réservation
                            .putMetadata("reservationId", String.valueOf(reservationId))

                            .addLineItem(
                                    SessionCreateParams.LineItem.builder()
                                            .setQuantity(1L)

                                            .setPriceData(
                                                    SessionCreateParams.LineItem.PriceData.builder()
                                                            .setCurrency("eur")

                                                            // ⚠️ Stripe veut centimes
                                                            .setUnitAmount((long) (amount * 100))

                                                            .setProductData(
                                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                            .setName("Réservation événementielle")
                                                                            .build()
                                                            )
                                                            .build()
                                            )
                                            .build()
                            )
                            .build();

            Session session = Session.create(params);

            // 🔥 URL de paiement Stripe
            return session.getUrl();

        } catch (Exception e) {
            throw new RuntimeException("Erreur Stripe : " + e.getMessage());
        }
    }

    @Override
    public String createCartCheckoutSession(Double totalAmount, List<Long> reservationIds) {

        Stripe.apiKey = secretKey;

        try {
            SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:8080/stripe-success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl("http://localhost:8080/stripe-cancel")
                    .putMetadata("reservationIds", String.join(",", reservationIds.stream().map(String::valueOf).toList()));

            for (Long reservationId : reservationIds) {
                paramsBuilder.addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("eur")
                                                .setUnitAmount((long) (totalAmount * 100 / reservationIds.size()))
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Réservation #" + reservationId)
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                );
            }

            Session session = Session.create(paramsBuilder.build());

            return session.getUrl();

        } catch (Exception e) {
            throw new RuntimeException("Erreur Stripe panier : " + e.getMessage());
        }
    }
}