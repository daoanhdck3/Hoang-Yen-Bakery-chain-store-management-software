package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateProductCodeReq {
    private String productName;
    private BigDecimal price;
    private BigDecimal minValue;

    private String imageSource;
    private Long categoryId;
}
