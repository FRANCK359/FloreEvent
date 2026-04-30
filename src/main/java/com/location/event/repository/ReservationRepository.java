package com.location.event.repository;

import com.location.event.entity.Reservation;
import com.location.event.entity.Reservation.ReservationStatus;
import com.location.event.entity.User;
import com.location.event.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUser(User user);
    List<Reservation> findByStatus(ReservationStatus status);
    Reservation findByUserAndProductAndStartDateAndEndDate(User user, Product product, LocalDate startDate, LocalDate endDate);
}