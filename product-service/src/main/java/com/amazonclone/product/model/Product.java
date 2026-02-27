package com.amazonclone.product.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "products")
public class Product {
    @Id private String id;
    @TextIndexed private String name;
    @Indexed(unique = true) private String slug;
    @TextIndexed private String description;
    @Builder.Default private String richDescription = "";
    @TextIndexed private String brand;
    private double price;
    @Builder.Default private double compareAtPrice = 0;
    private String categoryId;
    private String vendorId;
    @Builder.Default private List<String> images = new ArrayList<>();
    private String thumbnail;
    @Builder.Default private int countInStock = 0;
    @Builder.Default private double rating = 0;
    @Builder.Default private int numReviews = 0;
    @Builder.Default private boolean isFeatured = false;
    @Builder.Default private boolean isDeal = false;
    @TextIndexed @Builder.Default private List<String> tags = new ArrayList<>();
    @CreatedDate private Instant createdAt;
    @LastModifiedDate private Instant updatedAt;
}
