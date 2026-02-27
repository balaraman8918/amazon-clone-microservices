package com.amazonclone.product.controller;

import com.amazonclone.product.dto.PageResponse;
import com.amazonclone.product.model.Product;
import com.amazonclone.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<PageResponse<Product>> getProducts(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String sort, @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand, @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice, @RequestParam(required = false) Double rating) {
        return ResponseEntity.ok(productService.getProducts(page, limit, sort, category, brand, minPrice, maxPrice, rating));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<Product>> getFeatured(@RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(productService.getFeaturedProducts(limit));
    }

    @GetMapping("/deals")
    public ResponseEntity<List<Product>> getDeals(@RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(productService.getDealProducts(limit));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<Product> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getProductBySlug(slug));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Product> getById(@PathVariable String id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product,
            @RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
        product.setVendorId(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(product));
    }

    @PutMapping("/id/{id}")
    public ResponseEntity<Product> update(@PathVariable String id, @RequestBody Product updates,
            @RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
        return ResponseEntity.ok(productService.updateProduct(id, updates, userId, role));
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable String id,
            @RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
        productService.deleteProduct(id, userId, role);
        return ResponseEntity.ok(Map.of("message", "Product removed"));
    }
}
