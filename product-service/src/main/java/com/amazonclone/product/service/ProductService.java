package com.amazonclone.product.service;

import com.amazonclone.product.dto.PageResponse;
import com.amazonclone.product.event.*;
import com.amazonclone.product.model.*;
import com.amazonclone.product.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final MongoTemplate mongoTemplate;
    private final KafkaProducerService kafkaProducerService;

    @Cacheable(value = "products", key = "#page+'-'+#limit+'-'+#sort+'-'+#category+'-'+#brand+'-'+#minPrice+'-'+#maxPrice+'-'+#rating")
    public PageResponse<Product> getProducts(int page, int limit, String sort, String category,
                                              String brand, Double minPrice, Double maxPrice, Double rating) {
        Query query = new Query();
        if (category != null) {
            categoryRepository.findBySlug(category).ifPresent(cat ->
                query.addCriteria(Criteria.where("categoryId").is(cat.getId())));
        }
        if (brand != null)   query.addCriteria(Criteria.where("brand").regex(brand, "i"));
        if (minPrice != null || maxPrice != null) {
            Criteria pc = Criteria.where("price");
            if (minPrice != null) pc.gte(minPrice);
            if (maxPrice != null) pc.lte(maxPrice);
            query.addCriteria(pc);
        }
        if (rating != null)  query.addCriteria(Criteria.where("rating").gte(rating));

        Sort sortOption = switch (sort != null ? sort : "") {
            case "price_asc"  -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "rating"     -> Sort.by("rating").descending();
            case "name_asc"   -> Sort.by("name").ascending();
            case "name_desc"  -> Sort.by("name").descending();
            default           -> Sort.by("createdAt").descending();
        };

        long total = mongoTemplate.count(query, Product.class);
        query.with(PageRequest.of(page - 1, limit, sortOption));
        List<Product> products = mongoTemplate.find(query, Product.class);

        return PageResponse.<Product>builder()
            .products(products).page(page).pages((int) Math.ceil((double) total / limit)).total(total).build();
    }

    @Cacheable(value = "featured-products", key = "#limit")
    public List<Product> getFeaturedProducts(int limit) {
        return productRepository.findByIsFeaturedTrue().stream().limit(limit).toList();
    }

    @Cacheable(value = "deal-products", key = "#limit")
    public List<Product> getDealProducts(int limit) {
        return productRepository.findByIsDealTrueAndCompareAtPriceGreaterThan(0).stream().limit(limit).toList();
    }

    @Cacheable(value = "product-slug", key = "#slug")
    public Product getProductBySlug(String slug) {
        return productRepository.findBySlug(slug)
            .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public PageResponse<Product> getVendorProducts(String vendorId, int page, int limit, String sort) {
        Sort sortOption = switch (sort != null ? sort : "") {
            case "price_asc"  -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "name_asc"   -> Sort.by("name").ascending();
            default           -> Sort.by("createdAt").descending();
        };
        Page<Product> result = productRepository.findByVendorId(vendorId, PageRequest.of(page - 1, limit, sortOption));
        return PageResponse.<Product>builder()
            .products(result.getContent()).page(page).pages(result.getTotalPages()).total(result.getTotalElements()).build();
    }

    public Product createProduct(Product product) {
        Product saved = productRepository.save(product);
        kafkaProducerService.publishCacheInvalidate(ProductCacheInvalidateEvent.builder()
            .productId(saved.getId()).slug(saved.getSlug()).action("CREATE").build());
        return saved;
    }

    public Product updateProduct(String id, Product updates, String userId, String role) {
        Product product = getProductById(id);
        if ("vendor".equals(role) && !product.getVendorId().equals(userId))
            throw new RuntimeException("Not authorized to update this product");
        if (updates.getName() != null)        product.setName(updates.getName());
        if (updates.getDescription() != null) product.setDescription(updates.getDescription());
        if (updates.getPrice() > 0)           product.setPrice(updates.getPrice());
        if (updates.getCountInStock() >= 0)   product.setCountInStock(updates.getCountInStock());
        if (updates.getCategoryId() != null)  product.setCategoryId(updates.getCategoryId());
        if (updates.getBrand() != null)       product.setBrand(updates.getBrand());
        if (updates.getThumbnail() != null)   product.setThumbnail(updates.getThumbnail());
        product.setFeatured(updates.isFeatured());
        product.setDeal(updates.isDeal());
        Product saved = productRepository.save(product);
        kafkaProducerService.publishCacheInvalidate(ProductCacheInvalidateEvent.builder()
            .productId(saved.getId()).slug(saved.getSlug()).action("UPDATE").build());
        return saved;
    }

    public void deleteProduct(String id, String userId, String role) {
        Product product = getProductById(id);
        if ("vendor".equals(role) && !product.getVendorId().equals(userId))
            throw new RuntimeException("Not authorized to delete this product");
        productRepository.delete(product);
        kafkaProducerService.publishCacheInvalidate(ProductCacheInvalidateEvent.builder()
            .productId(id).slug(product.getSlug()).action("DELETE").build());
    }
}
