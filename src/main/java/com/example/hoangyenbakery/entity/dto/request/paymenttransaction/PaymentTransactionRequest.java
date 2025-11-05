package com.example.hoangyenbakery.entity.dto.request.paymenttransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransactionRequest {
    private Long transactionId;
    private Long orderId;
    private Long preorderId;
    private String transactionType; // PAYMENT, DEPOSIT, REFUND
    private BigDecimal amount;
    private String paymentMethod; // CASH, CARD, E-WALLET, BANK_TRANSFER
    private LocalDateTime transactionDate;
    private String status; // SUCCESS, FAILED, PENDING
    private String referenceNo;
    private String note;
}
