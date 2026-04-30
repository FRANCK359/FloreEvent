package com.location.event.controller;

import com.location.event.service.ReservationService;
import com.location.event.service.impl.ReservationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductAvailabilityController {

    private final ReservationServiceImpl reservationService;

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkAvailability(@PathVariable Long id) {
        boolean available = reservationService.checkAvailability(id);
        int stock = reservationService.getAvailableQuantity(id);
        return ResponseEntity.ok(Map.of("available", available, "stock", stock));
    }
}