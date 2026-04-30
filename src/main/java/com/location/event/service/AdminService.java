package com.location.event.service;

import com.location.event.entity.Product;
import com.location.event.entity.User;
import com.location.event.entity.Reservation;

import java.util.List;

public interface AdminService {
    long getTotalProducts();
    long getTotalUsers();
    long getTotalReservations();
    double getTotalRevenue();
    double getMonthlyRevenue();
    double getTodayRevenue();
    List<Product> getAllProducts();
    List<User> getAllUsers();
    List<Reservation> getAllReservations();
    Product getProduct(Long id);
    void saveProduct(Product product);
    void deleteProduct(Long id);
    void deleteUser(Long id);
    List<Product> searchProducts(String query);
    List<User> searchUsers(String query);
    void updateReservationStatus(Long id, String status);
    List<Reservation> getReservationsByStatus(String status);
}