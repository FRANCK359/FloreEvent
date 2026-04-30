package com.location.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    private String title;
    private String message;
    private String type;

    @ManyToOne
    private Reservation reservation;

    @ManyToOne
    private Product product;

    private Boolean isRead;
    private LocalDateTime createdAt;

    public static final String TYPE_PRODUCT = "PRODUCT";
    public static final String TYPE_RESERVATION = "RESERVATION";
    public static final String TYPE_PAYMENT = "PAYMENT";
    public static final String TYPE_GENERAL = "GENERAL";
    public static final String TYPE_CANCELLATION = "CANCELLATION";
    public static final String TYPE_RETURN = "RETURN";
    public static final String TYPE_DELIVERY = "DELIVERY";
    public static final String TYPE_FEEDBACK = "FEEDBACK";

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
    }
}