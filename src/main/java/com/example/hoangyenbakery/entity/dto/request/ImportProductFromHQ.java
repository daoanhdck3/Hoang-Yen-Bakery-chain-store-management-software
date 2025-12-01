package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.util.Map;

@Data
public class ImportProductFromHQ {
    private Long sendId;
    private String sendCode;
    private Map<Long,Integer> realQuantityReciver;
}
