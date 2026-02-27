package com.amazonclone.product.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "reviews")
@CompoundIndex(name = "product_user_unique", def = "{'productId': 1, 'userId': 1}", unique = true)
public class Review {
    @Id private String id;
    private String productId;
    private String userId;
    private String userName;
    @Builder.Default private String userAvatar = "";
    private int rating;
    private String title;
    private String comment;
    @Builder.Default private int helpful = 0;
    @CreatedDate private Instant createdAt;
    @LastModifiedDate private Instant updatedAt;
}
