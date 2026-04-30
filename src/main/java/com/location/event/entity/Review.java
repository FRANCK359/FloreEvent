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
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private User user;
    
    @ManyToOne
    private Product product;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private Integer rating;
    
    private LocalDateTime createdAt;
    
    @Column(columnDefinition = "TEXT")
    private String adminReply;
    
    private LocalDateTime adminReplyAt;
}