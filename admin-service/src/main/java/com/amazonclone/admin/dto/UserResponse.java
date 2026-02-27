package com.amazonclone.admin.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserResponse {
    private String id;
    private String name;
    private String email;
    private String role;
    private String avatar;
    private VendorProfileDto vendorProfile;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VendorProfileDto {
        private String companyName;
        private String slug;
        private boolean isApproved;
        private boolean isActive;
    }
}
