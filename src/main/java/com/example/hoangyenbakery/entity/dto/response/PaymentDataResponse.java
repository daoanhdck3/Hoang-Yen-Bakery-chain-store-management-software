package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDataResponse {
    private String id;
    private Long orderCode;
    private Double amount;
    private Double amountPaid;
    private Double amountRemaining;
    private String status;
    private Instant createdAt;
    private List<PaymentTransactionResponse> transactions;
    private Instant canceledAt;
    private String cancellationReason;
}