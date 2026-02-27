package com.amazonclone.auth.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {
    CUSTOMER, VENDOR, ADMIN;

    @JsonValue
    public String toLowercase() {
        return this.name().toLowerCase();
    }
}
