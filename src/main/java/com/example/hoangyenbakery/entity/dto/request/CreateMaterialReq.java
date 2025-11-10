package com.example.hoangyenbakery.entity.dto.request;

import jakarta.persistence.Column;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateMaterialReq {
    private String materialCode;
    private String materialName;
    private Long supplierId;
    private Long categoryId;
    private String imageSource;
    private String unitOfMeasure;
    private BigDecimal quantity ;
    private BigDecimal minStockLevel;
    private Integer shelfLifeDays;
    private BigDecimal unitCost ;
}
