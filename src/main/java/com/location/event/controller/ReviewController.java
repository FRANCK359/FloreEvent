package com.location.event.controller;

import com.location.event.entity.Product;
import com.location.event.entity.Review;
import com.location.event.entity.User;
import com.location.event.service.ProductService;
import com.location.event.service.ReviewService;
import com.location.event.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;
    private final ProductService productService;

    @GetMapping("/reviews")
    public String reviews(@RequestParam(value = "productId", required = false) Long productId, Model model) {
        model.addAttribute("reviews", reviewService.getAllReviews());
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("selectedProductId", productId);
        return "reviews";
    }

    @PostMapping("/reviews")
    public String addReview(@ModelAttribute Review review, @RequestParam Long productId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByEmail(email);
        Product product = productService.getById(productId);
        
        review.setUser(user);
        review.setProduct(product);
        reviewService.save(review);
        return "redirect:/reviews";
    }

    @PostMapping("/admin/review/reply/{id}")
    public String reply(@PathVariable Long id, @RequestParam String reply) {
        reviewService.reply(id, reply);
        return "redirect:/admin/reviews";
    }
}