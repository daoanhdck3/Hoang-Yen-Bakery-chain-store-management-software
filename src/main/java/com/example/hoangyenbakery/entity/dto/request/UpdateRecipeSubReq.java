package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class UpdateRecipeSubReq {
    private Long recipeDetailId;
    private String materialCode;
    private BigDecimal quantityRequired;
    private String unit;
}
