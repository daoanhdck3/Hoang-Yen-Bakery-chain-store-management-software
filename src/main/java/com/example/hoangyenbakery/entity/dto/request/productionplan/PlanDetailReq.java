package com.example.hoangyenbakery.entity.dto.request.productionplan;

import lombok.Data;

@Data
public class PlanDetailReq {
    private String productCode;
    private int quantity;
    private String note;
}
