package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class ImportPurchaseOrderReq {
    private String poNumber;
    private Map<Long, BigDecimal> poItemRealMap;
}
