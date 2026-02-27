package com.amazonclone.order.service;

import com.amazonclone.order.client.ProductServiceClient;
import com.amazonclone.order.dto.*;
import com.amazonclone.order.event.OrderCreatedEvent;
import com.amazonclone.order.model.*;
import com.amazonclone.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final KafkaProducerService kafkaProducerService;

    // ─── Create Orders (split by vendor) ─────────────────────────────────────

    public List<OrderResponse> createOrders(CreateOrderRequest request, String userId) {
        // Enrich each cart item with product details from product-service
        List<OrderItem> enrichedItems = request.getOrderItems().stream().map(itemDto -> {
            ProductResponse product = productServiceClient.getProductById(itemDto.getProductId());
            if (product == null) throw new RuntimeException("Product not found: " + itemDto.getProductId());
            if (product.getCountInStock() < itemDto.getQty())
                throw new RuntimeException("Insufficient stock for product: " + product.getName());

            return OrderItem.builder()
                    .productId(product.getId())
                    .name(product.getName())
                    .qty(itemDto.getQty())
                    .price(product.getPrice())
                    .image(product.getImage())
                    .vendorId(product.getVendorId())
                    .build();
        }).collect(Collectors.toList());

        // Build ShippingAddress
        CreateOrderRequest.ShippingAddressDto addrDto = request.getShippingAddress();
        ShippingAddress shippingAddress = ShippingAddress.builder()
                .fullName(addrDto.getFullName())
                .addressLine1(addrDto.getAddressLine1())
                .addressLine2(addrDto.getAddressLine2())
                .city(addrDto.getCity())
                .state(addrDto.getState())
                .postalCode(addrDto.getPostalCode())
                .country(addrDto.getCountry())
                .phone(addrDto.getPhone())
                .build();

        // Group items by vendorId → one Order per vendor
        Map<String, List<OrderItem>> itemsByVendor = enrichedItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getVendorId));

        List<Order> savedOrders = new ArrayList<>();

        for (Map.Entry<String, List<OrderItem>> entry : itemsByVendor.entrySet()) {
            String vendorId = entry.getKey();
            List<OrderItem> vendorItems = entry.getValue();

            double itemsPrice = roundTwo(vendorItems.stream()
                    .mapToDouble(i -> i.getPrice() * i.getQty()).sum());
            double taxPrice = roundTwo(itemsPrice * 0.08);
            double shippingPrice = itemsPrice <= 25.0 ? 5.99 : 0.0;
            double totalPrice = roundTwo(itemsPrice + taxPrice + shippingPrice);

            Order order = Order.builder()
                    .userId(userId)
                    .vendorId(vendorId)
                    .orderItems(vendorItems)
                    .shippingAddress(shippingAddress)
                    .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "MockPay")
                    .itemsPrice(itemsPrice)
                    .taxPrice(taxPrice)
                    .shippingPrice(shippingPrice)
                    .totalPrice(totalPrice)
                    .build();

            Order saved = orderRepository.save(order);
            savedOrders.add(saved);

            // Publish Kafka event
            List<OrderCreatedEvent.Item> eventItems = vendorItems.stream()
                    .map(i -> OrderCreatedEvent.Item.builder()
                            .productId(i.getProductId())
                            .quantity(i.getQty())
                            .build())
                    .collect(Collectors.toList());

            kafkaProducerService.publishOrderCreated(OrderCreatedEvent.builder()
                    .orderId(saved.getId())
                    .userId(userId)
                    .vendorId(vendorId)
                    .items(eventItems)
                    .totalPrice(totalPrice)
                    .createdAt(Instant.now().toString())
                    .build());
        }

        return savedOrders.stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ─── Get User Orders ──────────────────────────────────────────────────────

    public List<OrderResponse> getMyOrders(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ─── Get Order by ID ──────────────────────────────────────────────────────

    public OrderResponse getOrderById(String orderId, String userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        // Only owner or admin can view
        if (!"admin".equals(role) && !order.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return toResponse(order);
    }

    // ─── Pay Order ────────────────────────────────────────────────────────────

    public OrderResponse payOrder(String orderId, String userId, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (!"admin".equals(role) && !order.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order is not in PENDING state");
        }

        String transactionId = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        order.setPaymentResult(PaymentResult.builder()
                .status("PAID")
                .transactionId(transactionId)
                .paidAt(Instant.now())
                .build());
        order.setStatus(OrderStatus.PROCESSING);

        Order saved = orderRepository.save(order);

        kafkaProducerService.publishPaymentProcessed(
                saved.getId(), saved.getUserId(), saved.getVendorId(),
                saved.getTotalPrice(), transactionId);

        return toResponse(saved);
    }

    // ─── Update Order Status (admin/vendor) ───────────────────────────────────

    public OrderResponse updateOrderStatus(String orderId, String status, String role) {
        if (!"admin".equals(role) && !"vendor".equals(role)) {
            throw new RuntimeException("Access denied");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
        order.setStatus(newStatus);
        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(Instant.now());
        }
        return toResponse(orderRepository.save(order));
    }

    // ─── Get Vendor Orders ────────────────────────────────────────────────────

    public Map<String, Object> getVendorOrders(String vendorId, int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Order> pageResult = orderRepository.findByVendorId(vendorId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("orders", pageResult.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
        response.put("page", page);
        response.put("pages", pageResult.getTotalPages());
        response.put("total", pageResult.getTotalElements());
        return response;
    }

    // ─── Admin: Get All Orders ────────────────────────────────────────────────

    public Map<String, Object> getAllOrders(int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Order> pageResult = orderRepository.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("orders", pageResult.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
        response.put("page", page);
        response.put("pages", pageResult.getTotalPages());
        response.put("total", pageResult.getTotalElements());
        return response;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemResponse> items = order.getOrderItems() == null
                ? Collections.emptyList()
                : order.getOrderItems().stream().map(i -> OrderResponse.OrderItemResponse.builder()
                        .productId(i.getProductId())
                        .name(i.getName())
                        .qty(i.getQty())
                        .price(i.getPrice())
                        .image(i.getImage())
                        .vendorId(i.getVendorId())
                        .build()).collect(Collectors.toList());

        ShippingAddress addr = order.getShippingAddress();
        OrderResponse.ShippingAddressResponse addrResp = addr == null ? null
                : OrderResponse.ShippingAddressResponse.builder()
                        .fullName(addr.getFullName())
                        .addressLine1(addr.getAddressLine1())
                        .addressLine2(addr.getAddressLine2())
                        .city(addr.getCity())
                        .state(addr.getState())
                        .postalCode(addr.getPostalCode())
                        .country(addr.getCountry())
                        .phone(addr.getPhone())
                        .build();

        PaymentResult pr = order.getPaymentResult();
        OrderResponse.PaymentResultResponse prResp = pr == null ? null
                : OrderResponse.PaymentResultResponse.builder()
                        .status(pr.getStatus())
                        .transactionId(pr.getTransactionId())
                        .paidAt(pr.getPaidAt())
                        .build();

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .vendorId(order.getVendorId())
                .orderItems(items)
                .shippingAddress(addrResp)
                .paymentMethod(order.getPaymentMethod())
                .paymentResult(prResp)
                .itemsPrice(order.getItemsPrice())
                .taxPrice(order.getTaxPrice())
                .shippingPrice(order.getShippingPrice())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .deliveredAt(order.getDeliveredAt())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
