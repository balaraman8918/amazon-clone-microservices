package com.amazonclone.order.repository;

import com.amazonclone.order.model.Order;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByUserIdOrderByCreatedAtDesc(String userId);
    Page<Order> findByVendorId(String vendorId, Pageable pageable);
}
