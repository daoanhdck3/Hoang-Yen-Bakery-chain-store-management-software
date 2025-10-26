package com.example.hoangyenbakery.entity.dto.request.other;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateMinOfStockForMaterialReq {
    private Long materialId;

    private BigDecimal warnningValue;
    private String description;
}
