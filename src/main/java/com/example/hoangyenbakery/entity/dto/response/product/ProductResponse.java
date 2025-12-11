package com.example.hoangyenbakery.entity.dto.response.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {
    private Long productId;
    private String productCode;
    private String productName;
    private BigDecimal price;
    private String brand;
    private String imageSource;
    private Long categoryId;
    private Long quantity;
}
