package com.example.hoangyenbakery.entity.dto.request;

import jakarta.persistence.Column;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateRecipeSubReq {
    private String materialCode;
    private BigDecimal quantityRequired;
    private String unit;
}
