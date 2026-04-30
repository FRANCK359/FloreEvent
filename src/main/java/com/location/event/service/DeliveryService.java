package com.location.event.service;

import com.location.event.entity.User;

public interface DeliveryService {
    boolean isDeliveryAvailable(User user);
    double getDeliveryFee(User user);
    double calculateDistance(String fromCity, String toCity);
    String getDefaultDeliveryCity();
    double getDeliveryRadiusKm();
}