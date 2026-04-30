package com.location.event.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Column(unique = true)
    private String email;
    
    private String password;
    
    private String role;
    
    private String phone;
    
    private String address;
    
    private String city;
    
    private String photo;
    
    private String resetToken;
    
    private LocalDateTime resetTokenExpiry;
    
    private Boolean blocked;
    
    private LocalDateTime blockedAt;
    
    private String blockReason;
    
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
    
    public boolean isUser() {
        return "USER".equals(role);
    }
}