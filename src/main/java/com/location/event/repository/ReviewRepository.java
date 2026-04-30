package com.location.event.repository;

import com.location.event.entity.Review;
import com.location.event.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
}