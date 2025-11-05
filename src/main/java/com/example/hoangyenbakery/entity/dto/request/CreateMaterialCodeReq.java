package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateMaterialCodeReq {
    private String materialName;
    private BigDecimal minValue;
    private String description;
    private String uom;
}
