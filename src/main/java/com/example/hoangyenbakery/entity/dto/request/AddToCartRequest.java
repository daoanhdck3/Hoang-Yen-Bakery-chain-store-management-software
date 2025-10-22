package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddToCartRequest {
    private Long customerId;
    private Long productId;
    private BigDecimal quantity;
}
