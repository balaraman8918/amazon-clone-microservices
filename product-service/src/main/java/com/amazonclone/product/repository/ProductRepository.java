package com.amazonclone.product.repository;

import com.amazonclone.product.model.Product;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.*;

public interface ProductRepository extends MongoRepository<Product, String> {
    Optional<Product> findBySlug(String slug);
    Page<Product> findByVendorId(String vendorId, Pageable pageable);
    List<Product> findByIsFeaturedTrue();
    List<Product> findByIsDealTrueAndCompareAtPriceGreaterThan(double price);
}
