package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.util.Map;

@Data
public class ImportProductFromPlan {
    private Long planId;
    private Map<Long,Integer> realQuantityImport;
}
