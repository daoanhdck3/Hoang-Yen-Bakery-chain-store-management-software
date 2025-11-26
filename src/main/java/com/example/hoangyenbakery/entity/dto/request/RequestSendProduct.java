package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.util.Map;

@Data
public class RequestSendProduct {
    private Map<Long,Integer> realQuantitySend;
}
