package com.location.event.service;

import com.location.event.entity.Reservation;

public interface EmailService {
    void sendReservationEmail(Reservation reservation);
    void sendReservationConfirmed(String toEmail, String clientName, String productName, String startDate, String endDate, Double totalPrice);
    void sendReservationPaid(String toEmail, String clientName, String productName, Double totalPrice);
    void sendReservationCancelled(String toEmail, String clientName, String productName);
    void sendReservationReturned(String toEmail, String clientName, String productName);
    void sendFeedbackRequest(String toEmail, String clientName, Long reservationId);
    void sendDeliveryScheduled(String toEmail, String clientName, String address, String date);
    void sendPasswordResetEmail(String toEmail, String clientName, String resetLink);
    void sendSimpleEmail(String toEmail, String subject, String body);
    void sendNewProductNotification(String toEmail, String clientName, String productName, String description, Double price);
}