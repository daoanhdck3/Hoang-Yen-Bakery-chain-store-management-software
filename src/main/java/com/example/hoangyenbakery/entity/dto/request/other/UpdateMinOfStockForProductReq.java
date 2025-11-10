package com.example.hoangyenbakery.entity.dto.request.other;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class UpdateMinOfStockForProductReq {
    private String productCode;
    private BigDecimal warnningValue;
    private String description;
}
