package com.location.event.service.impl;

import com.location.event.entity.User;
import com.location.event.entity.Product;
import com.location.event.entity.Notification;
import com.location.event.repository.UserRepository;
import com.location.event.service.UserService;
import com.location.event.service.EmailService;
import com.location.event.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final NotificationRepository notificationRepository;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.name}")
    private String adminName;

    @Override
    public User register(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        return userRepository.save(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public User findByResetToken(String token) {
        return userRepository.findByResetToken(token).orElse(null);
    }

    @Override
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }

    public String generateResetToken(User user) {
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        return token;
    }

    @Bean
    public CommandLineRunner createAdmin() {
        return args -> {
            log.info("Initializing admin account: email={}, name={}", adminEmail, adminName);

            var existingAdmin = userRepository.findByEmail(adminEmail);

            if (existingAdmin.isEmpty()) {
                User admin = new User();
                admin.setName(adminName);
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole("ADMIN");
                userRepository.save(admin);
                log.info("✅ Default admin created: {}", adminEmail);
            } else {
                User admin = existingAdmin.get();
                if (!passwordEncoder.matches(adminPassword, admin.getPassword())) {
                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    userRepository.save(admin);
                    log.info("🔒 Default admin password updated for: {}", adminEmail);
                } else {
                    log.info("✔️ Admin already exists with correct password: {}", adminEmail);
                }
            }
        };
    }

    @Override
    @Transactional
    public void blockUser(Long userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Impossible de bloquer un administrateur");
        }
        
        user.setBlocked(true);
        user.setBlockedAt(LocalDateTime.now());
        user.setBlockReason(reason);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        user.setBlocked(false);
        user.setBlockedAt(null);
        user.setBlockReason(null);
        userRepository.save(user);
    }

    @Override
    public List<User> getBlockedUsers() {
        return userRepository.findAll().stream()
                .filter(u -> Boolean.TRUE.equals(u.getBlocked()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isUserBlocked(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        return user != null && Boolean.TRUE.equals(user.getBlocked());
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public void notifyNewProduct(Product product) {
        try {
            List<User> users = userRepository.findAll().stream()
                .filter(u -> "USER".equals(u.getRole()))
                .collect(Collectors.toList());
            
            for (User user : users) {
                try {
                    emailService.sendNewProductNotification(
                        user.getEmail(),
                        user.getName(),
                        product.getName(),
                        product.getDescription(),
                        product.getPrice()
                    );
                    
                    Notification notif = Notification.builder()
                        .user(user)
                        .title("Nouveau produit disponible")
                        .message("Le produit \"" + product.getName() + "\" est maintenant disponible a la location pour " + String.format("%.2f", product.getPrice()) + " €/jour")
                        .type(Notification.TYPE_PRODUCT)
                        .product(product)
                        .isRead(false)
                        .build();
                    notificationRepository.save(notif);
                    
                } catch (Exception e) {
                    log.error("Failed to notify user {}: {}", user.getEmail(), e.getMessage());
                }
            }
            
            log.info("Notified {} users about new product: {}", users.size(), product.getName());
        } catch (Exception e) {
            log.error("Error notifying users about new product: {}", e.getMessage());
        }
    }
}