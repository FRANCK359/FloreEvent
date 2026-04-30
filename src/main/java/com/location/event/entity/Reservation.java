package com.location.event.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Long totalDays;
    private Integer quantity;
    private Double unitPrice;
    private Double totalPrice;
    private String clientEmail;
    
    @ManyToOne
    private Product product;
    
    @ManyToOne
    private User user;
    
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = true, columnDefinition = "VARCHAR(20) CHECK (payment_type IN ('ONLINE', 'PICKUP', 'CARD_BANCAIRE'))")
    private PaymentType paymentType;

    private Boolean delivery;
    private Double deliveryFee;
    private String deliveryAddress;
    
    @Transient
    public void calculatePrice() {
        if (unitPrice == null || quantity == null || totalDays == null) {
            return;
        }
        double basePrice = unitPrice * quantity * totalDays;
        double deliveryCost = (deliveryFee != null && Boolean.TRUE.equals(delivery)) ? deliveryFee : 0.0;
        this.totalPrice = basePrice + deliveryCost;
    }
    
    public enum ReservationStatus {
        PENDING,
        PAID,
        CANCELLED,
        RETURNED
    }
    
    public enum PaymentType {
        ONLINE,
        PICKUP,
        CARD_BANCAIRE
    }
}