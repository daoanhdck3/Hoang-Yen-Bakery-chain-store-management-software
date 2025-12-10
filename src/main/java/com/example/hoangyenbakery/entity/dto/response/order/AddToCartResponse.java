package com.example.hoangyenbakery.entity.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddToCartResponse {
    private Long orderId;
    private String message;
    private Long customerId;
    private LocalDateTime orderDate;
    private String status;
    private Long branchId;
    private BigDecimal totalAmount;
    private BigDecimal netAmount;
    private BigDecimal discountAmount;
    private String paymentMethod;
    private List<CartItemResponse> items;
}
