package com.example.hoangyenbakery.entity.dto.request.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    private String productCode;
    private String productName;
    private String productType;
    private String uomDefault;
    private BigDecimal price;
    private String brand;
    private String imageSource;
    private String specification;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private Long categoryId;
    private Long branchId;
}
