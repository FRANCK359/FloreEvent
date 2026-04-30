package com.location.event.service;

import com.location.event.entity.User;
import com.location.event.entity.Product;

import java.util.List;

public interface UserService {
    User register(User user);
    User findByEmail(String email);
    User saveUser(User user);
    User findByResetToken(String token);
    void updatePassword(User user, String newPassword);
    
    void blockUser(Long userId, String reason);
    void unblockUser(Long userId);
    List<User> getBlockedUsers();
    boolean isUserBlocked(String email);
    User findById(Long id);
    
    void notifyNewProduct(Product product);
}