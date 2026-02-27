package com.amazonclone.auth.util;

public class SlugUtil {
    public static String toSlug(String text) {
        return text.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
