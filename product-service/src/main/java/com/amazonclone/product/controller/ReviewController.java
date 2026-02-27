package com.amazonclone.product.controller;

import com.amazonclone.product.model.Review;
import com.amazonclone.product.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<Map<String, Object>> getReviews(@PathVariable String productId,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reviewService.getProductReviews(productId, page, limit));
    }

    @PostMapping("/products/{productId}/reviews")
    public ResponseEntity<Review> create(@PathVariable String productId, @RequestBody Review review,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", required = false) String userName,
            @RequestHeader(value = "X-User-Avatar", required = false) String avatar) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(reviewService.createReview(productId, userId, userName, avatar, review));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Review> update(@PathVariable String id, @RequestBody Review review,
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(reviewService.updateReview(id, userId, review));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable String id,
            @RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
        reviewService.deleteReview(id, userId, role);
        return ResponseEntity.ok(Map.of("message", "Review removed"));
    }
}
