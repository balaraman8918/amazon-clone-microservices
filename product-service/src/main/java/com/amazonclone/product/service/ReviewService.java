package com.amazonclone.product.service;

import com.amazonclone.product.model.*;
import com.amazonclone.product.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;

    public Map<String, Object> getProductReviews(String productId, int page, int limit) {
        Page<Review> result = reviewRepository.findByProductId(productId,
            PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));
        return Map.of("reviews", result.getContent(), "page", page,
                      "pages", result.getTotalPages(), "total", result.getTotalElements());
    }

    public Review createReview(String productId, String userId, String userName, String userAvatar, Review reviewData) {
        if (!productRepository.existsById(productId))              throw new RuntimeException("Product not found");
        if (reviewRepository.existsByProductIdAndUserId(productId, userId)) throw new RuntimeException("Already reviewed");
        reviewData.setProductId(productId);
        reviewData.setUserId(userId);
        reviewData.setUserName(userName);
        reviewData.setUserAvatar(userAvatar != null ? userAvatar : "");
        Review saved = reviewRepository.save(reviewData);
        recalculateProductRating(productId);
        return saved;
    }

    public Review updateReview(String reviewId, String userId, Review updates) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new RuntimeException("Review not found"));
        if (!review.getUserId().equals(userId)) throw new RuntimeException("Not authorized");
        if (updates.getRating() > 0)            review.setRating(updates.getRating());
        if (updates.getTitle() != null)         review.setTitle(updates.getTitle());
        if (updates.getComment() != null)       review.setComment(updates.getComment());
        Review saved = reviewRepository.save(review);
        recalculateProductRating(review.getProductId());
        return saved;
    }

    public void deleteReview(String reviewId, String userId, String role) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new RuntimeException("Review not found"));
        if (!review.getUserId().equals(userId) && !"admin".equals(role)) throw new RuntimeException("Not authorized");
        String productId = review.getProductId();
        reviewRepository.delete(review);
        recalculateProductRating(productId);
    }

    @SuppressWarnings("unchecked")
    private void recalculateProductRating(String productId) {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("productId").is(productId)),
            Aggregation.group("productId").avg("rating").as("avgRating").count().as("numReviews")
        );
        AggregationResults<Map> results = mongoTemplate.aggregate(agg, Review.class, Map.class);
        Map result = results.getUniqueMappedResult();
        productRepository.findById(productId).ifPresent(product -> {
            if (result != null) {
                product.setRating(Math.round(((Number) result.get("avgRating")).doubleValue() * 10.0) / 10.0);
                product.setNumReviews(((Number) result.get("numReviews")).intValue());
            } else {
                product.setRating(0); product.setNumReviews(0);
            }
            productRepository.save(product);
        });
    }
}
