package com.example.hoangyenbakery.entity.dto.messenger.preorder;

import com.example.hoangyenbakery.entity.dto.request.preorder.ListProductPreOrderReq;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderRequest {
    private Long branchId;
    private String shipAddress;
    private String shipPhone;
    private LocalDate shipDate;
    private LocalTime shipTime;
    private String note;
    private List<ListProductPreOrderReq> products = new ArrayList<>();
}

