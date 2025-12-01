package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PlanDetailRes {
    private Long fromBranchId;
    private Long preorderId;
    private Long preOrderDetailId;
    private String productCode;
    private int quantity;
    private String note;
}
