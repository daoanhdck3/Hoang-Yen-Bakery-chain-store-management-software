package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreatePaymentRequest {
    private String productName;
    private String description;
    private String returnUrl = "http://localhost:8080/api/payment/create";
    private int price;
    private String cancelUrl = "";
}
