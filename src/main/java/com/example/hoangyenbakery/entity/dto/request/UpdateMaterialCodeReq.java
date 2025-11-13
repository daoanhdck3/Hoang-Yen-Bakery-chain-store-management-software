package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateMaterialCodeReq {
    private String materialName;
    private String description;
}
