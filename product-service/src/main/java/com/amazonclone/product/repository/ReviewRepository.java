package com.amazonclone.product.repository;

import com.amazonclone.product.model.Review;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReviewRepository extends MongoRepository<Review, String> {
    Page<Review> findByProductId(String productId, Pageable pageable);
    boolean existsByProductIdAndUserId(String productId, String userId);
}
