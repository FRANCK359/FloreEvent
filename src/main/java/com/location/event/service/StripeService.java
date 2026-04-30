package com.location.event.service;

import java.util.List;

public interface StripeService {

    String createCheckoutSession(Double amount, Long reservationId);

    String createCartCheckoutSession(Double totalAmount, List<Long> reservationIds);
}