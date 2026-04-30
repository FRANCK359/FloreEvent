package com.location.event.service;

import com.location.event.entity.Reservation;
import com.location.event.entity.User;
import com.location.event.entity.Product;

import java.util.List;

public interface ReservationService {
    Reservation save(Reservation reservation);
    Reservation saveWithNotification(Reservation reservation, boolean sendNotification);
    List<Reservation> getByUser(User user);
    Reservation getById(Long id);
    Reservation findByUserAndProductAndDates(User user, Product product, java.time.LocalDate startDate, java.time.LocalDate endDate);
    
    Reservation confirmPayment(Long reservationId);
    void cancelReservation(Long reservationId);
    void markAsReturned(Long reservationId);
    void deleteReservation(Long reservationId);
    boolean checkAvailability(Long productId);
    int getAvailableQuantity(Long productId);
}