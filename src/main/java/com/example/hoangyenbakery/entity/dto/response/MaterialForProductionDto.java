package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialForProductionDto {
    private String materialCode;
    private String materialName;
    private String unit;
    private BigDecimal totalMaterialRequest;
}
