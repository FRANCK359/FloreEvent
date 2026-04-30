package com.location.event.service.impl;

import com.location.event.entity.User;
import com.location.event.service.DeliveryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;

@Slf4j
@Service
public class DeliveryServiceImpl implements DeliveryService {

    @Value("${app.delivery.city:Paris}")
    private String defaultDeliveryCity;

    @Value("${app.delivery.radius:50}")
    private double deliveryRadiusKm;

    @Value("${app.delivery.fee:25}")
    private double defaultDeliveryFee;

    private static final Set<String> PARIS_REGION = Set.of(
        "paris", "levallois-perret", "courbevoie", "nanterre", "colombes",
        "boulogne-billancourt", "issy-les-moulineaux", "vanves", "malakoff",
        "saint-cloud", "rueil-malmaison", "puteaux", "la-defense"
    );

    private static final Set<String> LYON_REGION = Set.of(
        "lyon", "villeurbanne", "caluire-et-cuire", "bron", "venissieux"
    );

    @Override
    public boolean isDeliveryAvailable(User user) {
        if (user == null) return false;
        
        String city = user.getCity();
        if (city == null || city.isBlank()) return false;
        
        String normalizedCity = city.toLowerCase().trim();
        
        return PARIS_REGION.contains(normalizedCity) || 
               LYON_REGION.contains(normalizedCity) ||
               normalizedCity.equals(defaultDeliveryCity.toLowerCase());
    }

    @Override
    public double getDeliveryFee(User user) {
        if (!isDeliveryAvailable(user)) {
            return 0;
        }
        return defaultDeliveryFee;
    }

    @Override
    public double calculateDistance(String fromCity, String toCity) {
        double fromLat = getCityLatitude(fromCity);
        double fromLon = getCityLongitude(fromCity);
        double toLat = getCityLatitude(toCity);
        double toLon = getCityLongitude(toCity);
        
        return calculateHaversineDistance(fromLat, fromLon, toLat, toLon);
    }

    @Override
    public String getDefaultDeliveryCity() {
        return defaultDeliveryCity;
    }

    @Override
    public double getDeliveryRadiusKm() {
        return deliveryRadiusKm;
    }

    private double getCityLatitude(String city) {
        if (city == null) return 0;
        switch (city.toLowerCase()) {
            case "paris": return 48.8566;
            case "lyon": return 45.7640;
            case "bordeaux": return 44.8378;
            case "marseille": return 43.2965;
            case "lille": return 50.6292;
            case "toulouse": return 43.6047;
            case "nantes": return 47.2184;
            default: return 48.8566;
        }
    }

    private double getCityLongitude(String city) {
        if (city == null) return 0;
        switch (city.toLowerCase()) {
            case "paris": return 2.3522;
            case "lyon": return 4.8357;
            case "bordeaux": return -0.5792;
            case "marseille": return 5.3698;
            case "lille": return 3.0573;
            case "toulouse": return 1.4541;
            case "nantes": return -1.5526;
            default: return 2.3522;
        }
    }

    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
}