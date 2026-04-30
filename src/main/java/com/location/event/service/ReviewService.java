package com.location.event.service;

import com.location.event.entity.Review;
import com.location.event.entity.Product;
import java.util.List;

public interface ReviewService {
    List<Review> getAllReviews();
    List<Review> getReviewsByProduct(Product product);
    Review save(Review review);
    void reply(Long reviewId, String reply);
}