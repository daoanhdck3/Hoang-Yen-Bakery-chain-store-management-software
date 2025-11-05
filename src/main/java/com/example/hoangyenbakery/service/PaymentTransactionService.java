package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.PaymentTransaction;
import com.example.hoangyenbakery.entity.dto.request.paymenttransaction.PaymentTransactionRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;

public interface PaymentTransactionService {
    ServiceResult<PaymentTransaction> addPaymentTransaction(PaymentTransactionRequest request);

    ServiceResult<PaymentTransaction> successPaymentTransaction(String orderCode);

    ServiceResult<PaymentTransaction> failedPaymentTransaction(String orderCode, String reason);
}
