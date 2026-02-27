package com.amazonclone.product.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class UploadService {

    @Value("${upload.dir:uploads/products}")
    private String uploadDir;

    private static final List<String> ALLOWED = List.of("image/jpeg","image/jpg","image/png","image/webp","image/gif");
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    public String uploadSingle(MultipartFile file, String userId) throws IOException {
        validate(file);
        return save(file, userId);
    }

    public List<String> uploadMultiple(MultipartFile[] files, String userId) throws IOException {
        List<String> urls = new ArrayList<>();
        for (MultipartFile f : files) { validate(f); urls.add(save(f, userId)); }
        return urls;
    }

    private void validate(MultipartFile f) {
        if (f.getSize() > MAX_SIZE)             throw new RuntimeException("File too large. Max 5MB");
        if (!ALLOWED.contains(f.getContentType())) throw new RuntimeException("Invalid file type");
    }

    private String save(MultipartFile f, String userId) throws IOException {
        String name = Objects.requireNonNull(f.getOriginalFilename());
        String ext  = name.substring(name.lastIndexOf("."));
        String filename = userId + "-" + System.currentTimeMillis() + ext;
        Path dir = Paths.get(uploadDir);
        Files.createDirectories(dir);
        Files.copy(f.getInputStream(), dir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/products/" + filename;
    }
}
