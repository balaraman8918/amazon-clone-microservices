package com.amazonclone.auth.dto;

import com.amazonclone.auth.model.VendorProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String name;
    private String email;
    private String role;          // lowercase: "customer", "vendor", "admin"
    private String avatar;
    private VendorProfile vendorProfile;
}
