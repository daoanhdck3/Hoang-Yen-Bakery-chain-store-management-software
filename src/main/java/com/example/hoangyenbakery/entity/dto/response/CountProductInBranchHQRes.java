package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CountProductInBranchHQRes {
    private String productCode;
    private String productName;
    private BigDecimal price;
    private String imageSource;
    private Long categoryId;
    private Long productionBatch;
    private Long productSend;
    private Long sumQuantity;
}
