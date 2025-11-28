package com.example.hoangyenbakery.entity.dto.request.productionplan;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PlanDetailReq {
    private Long fromBranchId;
    private Long preorderDetailId;
    private String productCode;
    private int quantity;
    private String note;
}
