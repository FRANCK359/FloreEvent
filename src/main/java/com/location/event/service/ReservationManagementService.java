package com.location.event.service;

import com.location.event.entity.Reservation;

public interface ReservationManagementService {
    void markAsPaid(Long reservationId);
    void markAsReturned(Long reservationId);
    void cancelReservation(Long reservationId);
    void requestFeedback(Long reservationId);
    void handleDelivery(Long reservationId, boolean delivery);
}