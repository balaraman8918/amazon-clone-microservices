package com.amazonclone.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorProfile {
    private String companyName;
    private String slug;
    private String description = "";
    private String logo = "";
    private String phone = "";
    private boolean isApproved = false;
    private boolean isActive = true;
}
