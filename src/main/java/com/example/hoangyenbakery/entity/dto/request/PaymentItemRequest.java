package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentItemRequest {
    private String name;
    private Integer quantity;
    private Double price;
    private String unit;
    private Double taxPercentage;
}