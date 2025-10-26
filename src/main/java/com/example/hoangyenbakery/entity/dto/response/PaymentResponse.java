package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private String code;
    private String desc;
    private PaymentDataResponse data;
    private String signature;
}