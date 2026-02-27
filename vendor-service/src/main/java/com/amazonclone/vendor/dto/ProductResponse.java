package com.amazonclone.vendor.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductResponse {
    private String id;
    private String name;
    private String slug;
    private double price;
    private int countInStock;
    private String image;
    private String vendorId;
    private boolean isFeatured;
}
