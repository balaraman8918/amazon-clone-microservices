package com.amazonclone.product.controller;

import com.amazonclone.product.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {
    private final UploadService uploadService;

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadSingle(
            @RequestParam("image") MultipartFile file, @RequestHeader("X-User-Id") String userId) throws IOException {
        return ResponseEntity.ok(Map.of("url", uploadService.uploadSingle(file, userId)));
    }

    @PostMapping("/multiple")
    public ResponseEntity<Map<String, List<String>>> uploadMultiple(
            @RequestParam("images") MultipartFile[] files, @RequestHeader("X-User-Id") String userId) throws IOException {
        return ResponseEntity.ok(Map.of("urls", uploadService.uploadMultiple(files, userId)));
    }
}
