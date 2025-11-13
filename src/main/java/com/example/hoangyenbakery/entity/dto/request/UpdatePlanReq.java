package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdatePlanReq {
    private String planName;
    private LocalDate planDate;
    private String productionShift;
    private String note;
}
