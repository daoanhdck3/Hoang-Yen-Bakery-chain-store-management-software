package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
    private Long orderCode;
    private Double amount;
    private String description;

    private String buyerName;
    private String buyerCompanyName;
    private String buyerTaxCode;
    private String buyerAddress;
    private String buyerEmail;
    private String buyerPhone;

    private List<PaymentItemRequest> items;

    private String cancelUrl;
    private String returnUrl;
    private PaymentInvoiceRequest invoice;

    private Long expiredAt;
    private String signature;
}