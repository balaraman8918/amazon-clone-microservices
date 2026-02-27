package com.amazonclone.order.dto;

import lombok.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateOrderRequest {

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemDto> orderItems;

    @NotNull(message = "Shipping address is required")
    @Valid
    private ShippingAddressDto shippingAddress;

    private String paymentMethod = "MockPay";

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemDto {
        @NotBlank private String productId;
        @Min(1) private int qty;
        // Fields resolved from product-service:
        private String name;
        private double price;
        private String image;
        private String vendorId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ShippingAddressDto {
        @NotBlank private String fullName;
        @NotBlank private String addressLine1;
        private String addressLine2;
        @NotBlank private String city;
        @NotBlank private String state;
        @NotBlank private String postalCode;
        @NotBlank private String country;
        @NotBlank private String phone;
    }
}
