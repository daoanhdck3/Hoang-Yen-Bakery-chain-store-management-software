package com.example.hoangyenbakery.entity.dto.jpa;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MaterialCountDto {
    private String materialCode;
    private String materialName;
    private String unitOfMeasure;
    private BigDecimal totalQuantity;
}
