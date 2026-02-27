package com.amazonclone.product.service;

import com.amazonclone.product.dto.PageResponse;
import com.amazonclone.product.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final MongoTemplate mongoTemplate;

    public PageResponse<Product> search(String q, int page, int limit) {
        TextCriteria textCriteria = TextCriteria.forDefaultLanguage().matchingAny(q.split("\\s+"));
        Query query = TextQuery.queryText(textCriteria).sortByScore();
        long total = mongoTemplate.count(new Query(Criteria.where("name").regex(q, "i")), Product.class);
        query.with(PageRequest.of(page - 1, limit));
        List<Product> products = mongoTemplate.find(query, Product.class);
        return PageResponse.<Product>builder()
            .products(products).page(page).pages((int) Math.ceil((double) total / limit)).total(total).build();
    }

    public List<Map<String, String>> getSuggestions(String q) {
        if (q == null || q.isBlank()) return List.of();
        Query query = new Query(Criteria.where("name").regex(q, "i")).limit(7);
        query.fields().include("name").include("slug").include("thumbnail");
        return mongoTemplate.find(query, Product.class).stream()
            .map(p -> Map.of("name", p.getName(), "slug", p.getSlug(),
                             "thumbnail", p.getThumbnail() != null ? p.getThumbnail() : ""))
            .toList();
    }
}
