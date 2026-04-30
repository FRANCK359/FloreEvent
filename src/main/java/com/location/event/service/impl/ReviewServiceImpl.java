package com.location.event.service.impl;

import com.location.event.entity.Notification;
import com.location.event.entity.Product;
import com.location.event.entity.Review;
import com.location.event.entity.User;
import com.location.event.repository.ReviewRepository;
import com.location.event.service.NotificationService;
import com.location.event.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Review> getReviewsByProduct(Product product) {
        return reviewRepository.findByProductOrderByCreatedAtDesc(product);
    }

    @Override
    public Review save(Review review) {
        review.setCreatedAt(LocalDateTime.now());
        return reviewRepository.save(review);
    }

    @Override
    public void reply(Long reviewId, String reply) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review != null && reply != null && !reply.isEmpty()) {
            review.setAdminReply(reply);
            review.setAdminReplyAt(LocalDateTime.now());
            reviewRepository.save(review);
            
            if (review.getUser() != null && review.getProduct() != null) {
                notificationService.create(
                    review.getUser(),
                    "Réponse à votre avis",
                    "L'équipe FloreLocation a répondu à votre avis sur " + review.getProduct().getName(),
                    Notification.TYPE_GENERAL
                );
            }
        }
    }
}