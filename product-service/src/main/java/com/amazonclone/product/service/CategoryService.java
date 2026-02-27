package com.amazonclone.product.service;

import com.amazonclone.product.model.Category;
import com.amazonclone.product.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Cacheable(value = "categories", key = "'all'")
    public List<Category> getAll() { return categoryRepository.findAll(); }

    public Category getBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
            .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    @CacheEvict(value = "categories", allEntries = true)
    public Category create(Category category) { return categoryRepository.save(category); }

    @CacheEvict(value = "categories", allEntries = true)
    public Category update(String id, Category updates) {
        Category cat = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        if (updates.getName() != null)        cat.setName(updates.getName());
        if (updates.getDescription() != null) cat.setDescription(updates.getDescription());
        if (updates.getImage() != null)       cat.setImage(updates.getImage());
        return categoryRepository.save(cat);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public void delete(String id) { categoryRepository.deleteById(id); }
}
