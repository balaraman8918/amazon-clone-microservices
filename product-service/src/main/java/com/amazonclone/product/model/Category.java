package com.amazonclone.product.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "categories")
public class Category {
    @Id private String id;
    @Indexed(unique = true) private String name;
    @Indexed(unique = true) private String slug;
    private String image;
    private String parentId;
    @Builder.Default private String description = "";
    @CreatedDate private Instant createdAt;
    @LastModifiedDate private Instant updatedAt;
}
