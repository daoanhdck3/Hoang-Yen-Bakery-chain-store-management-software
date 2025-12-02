package com.example.hoangyenbakery.entity.dto.request.preorder;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class PreOrderReq {
    private List<ListProductPreOrderReq> listProductPreOrderReq;
//    private Long branchId;
    private String shipAddress;
    private String shipPhone;
    private LocalDate shipDate;
    private LocalTime shipTime;
    private BigDecimal depositAmount;
    private String note;
}
