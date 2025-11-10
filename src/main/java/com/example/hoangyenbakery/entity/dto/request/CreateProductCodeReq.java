package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateProductCodeReq {
    private String productCode;
    private String productName;
    private BigDecimal price;
    private BigDecimal minValue;
}
