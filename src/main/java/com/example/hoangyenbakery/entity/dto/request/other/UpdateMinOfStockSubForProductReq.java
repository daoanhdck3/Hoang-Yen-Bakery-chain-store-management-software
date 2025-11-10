package com.example.hoangyenbakery.entity.dto.request.other;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateMinOfStockSubForProductReq {
    private String productCode;
    private Long warehouseId;
    private BigDecimal warnningValue;
    private String description;
}
