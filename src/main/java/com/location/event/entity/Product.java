package com.location.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(length = 1000)
    private String description;
    private Double price;
    private Double originalPrice;
    private Integer discountPercent;
    private Boolean onSale;
    private LocalDateTime saleEndDate;
    private Integer quantity;
    private Integer reservedQuantity;
    private Integer reservedTotalQuantity;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
    private String image;

    @Transient
    public boolean isOnSale() {
        if (onSale == null || !onSale) return false;
        if (saleEndDate == null) return true;
        return saleEndDate.isAfter(LocalDateTime.now());
    }

    @Transient
    public Double getDisplayPrice() {
        if (isOnSale() && discountPercent != null && discountPercent > 0 && price != null && originalPrice == null) {
            return price * (100 - discountPercent) / 100.0;
        }
        if (isOnSale() && originalPrice != null) {
            return originalPrice * (100 - discountPercent) / 100.0;
        }
        return price;
    }

    @Transient
    public Integer getDiscountPercent() {
        if (discountPercent == null) return 0;
        return discountPercent;
    }

    @Transient
    public Integer getAvailableQuantity() {
        if (quantity == null) return 0;
        int reserved = (reservedTotalQuantity != null) ? reservedTotalQuantity : 0;
        return Math.max(0, quantity - reserved);
    }

    @Transient
    public boolean isAvailable() {
        return getAvailableQuantity() > 0;
    }

    @Transient
    public boolean hasStock(Integer requestedQty) {
        return requestedQty != null && requestedQty > 0 && getAvailableQuantity() >= requestedQty;
    }

    public void reserveStock(Integer qty) {
        if (qty == null || qty <= 0) return;
        int current = (reservedTotalQuantity != null) ? reservedTotalQuantity : 0;
        reservedTotalQuantity = current + qty;
    }

    public void releaseStock(Integer qty) {
        if (qty == null || qty <= 0) return;
        int current = (reservedTotalQuantity != null) ? reservedTotalQuantity : 0;
        reservedTotalQuantity = Math.max(0, current - qty);
    }
}
