package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.PaymentTransaction;
import com.example.hoangyenbakery.entity.dto.request.paymenttransaction.PaymentTransactionRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.OrderRepository;
import com.example.hoangyenbakery.repository.PaymentTransactionRepository;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.PaymentTransactionService;
import com.example.hoangyenbakery.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.example.hoangyenbakery.entity.enums.OrderStatus.DONE;
import static com.example.hoangyenbakery.entity.enums.OrderStatus.WAITING_PAYMENT;
import static com.example.hoangyenbakery.entity.enums.PaymentStatus.SUCCESS;
import static javax.management.remote.JMXConnectionNotification.FAILED;

@Service
@RequiredArgsConstructor
public class PaymentTransactionServiceImpl implements PaymentTransactionService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderRepository orderRepository;

    private final WarehouseService warehouseService;
    private final CustomerService customerService;

    @Override
    public ServiceResult<PaymentTransaction> addPaymentTransaction(PaymentTransactionRequest request) {
        if(request == null)
            throw new RequestNullException("Payment transaction data cannot be null");
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setOrderId(request.getOrderId());
        transaction.setAmount(request.getAmount());
        transaction.setStatus(request.getStatus());
        transaction.setPreorderId(request.getPreorderId());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setReferenceNo(request.getReferenceNo());
        PaymentTransaction response = paymentTransactionRepository.save(transaction);
        return ServiceResult.success(response, "Create payment transaction successfully");
    }

    @Override
    public ServiceResult<PaymentTransaction> successPaymentTransaction(String orderCode){
        if(orderCode == null)
            throw new RequestNullException("Payment transaction data cannot be null");
        PaymentTransaction transaction = paymentTransactionRepository.findByReferenceNoAndIsDeletedFalse(orderCode);
        if(transaction == null)
            throw new RequestNullException("Payment transaction not found");
        transaction.setStatus(String.valueOf(SUCCESS));
        PaymentTransaction response = paymentTransactionRepository.save(transaction);
        Order order = orderRepository.findByOrderIdAndStatus(transaction.getOrderId(), String.valueOf(WAITING_PAYMENT)).orElse(null);
        if(order == null)
            throw new RequestNullException("Order not found");
        order.setStatus(String.valueOf(DONE));
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        if(order.getCustomerId() != null){
            customerService.updateCustomerAfterPayment(order.getCustomerId(), order);
        }
        Boolean updateWarehouse = warehouseService.updateWarehouseByOrderId(order.getOrderId());
        if(!updateWarehouse)
            throw new RequestNullException("Warehouse not found");
        return ServiceResult.success(response, "Update payment transaction successfully");

    }
    @Override
    public ServiceResult<PaymentTransaction> failedPaymentTransaction(String orderCode, String reason){
        if(orderCode == null)
            throw new RequestNullException("Payment transaction data cannot be null");
        PaymentTransaction transaction = paymentTransactionRepository.findByReferenceNoAndIsDeletedFalse(orderCode);
        if(transaction == null)
            throw new RequestNullException("Payment transaction not found");
        transaction.setStatus(FAILED);
        transaction.setNote(reason);
        PaymentTransaction response = paymentTransactionRepository.save(transaction);
        return ServiceResult.success(response, "Update payment transaction successfully");

    }


}
