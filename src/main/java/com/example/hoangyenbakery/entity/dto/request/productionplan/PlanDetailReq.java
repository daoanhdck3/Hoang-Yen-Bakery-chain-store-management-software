package com.example.hoangyenbakery.entity.dto.request.productionplan;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanDetailReq {
    private Long fromBranchId;
    private Long preorderId;
    private String productCode;
    private int quantity;
    private String note;
}
