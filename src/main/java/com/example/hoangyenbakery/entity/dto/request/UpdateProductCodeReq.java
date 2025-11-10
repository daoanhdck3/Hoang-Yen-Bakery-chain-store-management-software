package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateProductCodeReq {
    private String productName;
    private BigDecimal price;
}
