package com.example.hoangyenbakery.entity.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentInvoiceRequest {
    private Boolean buyerNotGetInvoice;
    private Double taxPercentage;
}