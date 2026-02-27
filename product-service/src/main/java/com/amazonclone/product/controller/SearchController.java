package com.amazonclone.product.controller;

import com.amazonclone.product.dto.PageResponse;
import com.amazonclone.product.model.Product;
import com.amazonclone.product.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<PageResponse<Product>> search(@RequestParam String q,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(searchService.search(q, page, limit));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<Map<String, String>>> suggestions(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(searchService.getSuggestions(q));
    }
}
