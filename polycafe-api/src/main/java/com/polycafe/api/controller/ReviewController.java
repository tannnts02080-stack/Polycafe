package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.Review;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.ReviewRepository;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReviewController(ReviewRepository reviewRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Review>> createReview(
            @RequestBody ReviewRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Review review = new Review(user, product, request.getRating(), request.getComment());
        Review savedReview = reviewRepository.save(review);
        
        return ResponseEntity.ok(ApiResponse.<Review>builder()
                .success(true)
                .message("Đã gửi đánh giá thành công!")
                .data(savedReview)
                .build());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<Review>>> getProductReviews(@PathVariable Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        List<Review> reviews = reviewRepository.findByProductOrderByCreatedAtDesc(product);
        return ResponseEntity.ok(ApiResponse.<List<Review>>builder()
                .success(true)
                .data(reviews)
                .build());
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Review>>> getMyReviews(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<Review> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.<List<Review>>builder()
                .success(true)
                .data(reviews)
                .build());
    }

    public static class ReviewRequest {
        private Long productId;
        private Integer rating;
        private String comment;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
