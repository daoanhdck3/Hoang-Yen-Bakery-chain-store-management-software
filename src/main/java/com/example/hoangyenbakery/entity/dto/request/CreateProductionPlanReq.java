package com.example.hoangyenbakery.entity.dto.request;

import jakarta.persistence.Column;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateProductionPlanReq {
    private LocalDate planDate;
    private String productionShift;
    private String description;
}
