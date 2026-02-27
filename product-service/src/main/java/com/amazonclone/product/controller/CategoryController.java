package com.amazonclone.product.controller;

import com.amazonclone.product.model.Category;
import com.amazonclone.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping           public ResponseEntity<List<Category>> getAll()                                           { return ResponseEntity.ok(categoryService.getAll()); }
    @GetMapping("/{slug}") public ResponseEntity<Category> getBySlug(@PathVariable String slug)                   { return ResponseEntity.ok(categoryService.getBySlug(slug)); }
    @PostMapping          public ResponseEntity<Category> create(@RequestBody Category cat)                       { return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(cat)); }
    @PutMapping("/id/{id}") public ResponseEntity<Category> update(@PathVariable String id, @RequestBody Category cat) { return ResponseEntity.ok(categoryService.update(id, cat)); }
    @DeleteMapping("/id/{id}") public ResponseEntity<Map<String, String>> delete(@PathVariable String id)         { categoryService.delete(id); return ResponseEntity.ok(Map.of("message", "Deleted")); }
}
