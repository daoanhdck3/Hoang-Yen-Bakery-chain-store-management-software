package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.paymenttransaction.PaymentTransactionRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import com.example.hoangyenbakery.repository.OrderRepository;
import com.example.hoangyenbakery.repository.PaymentTransactionRepository;
import com.example.hoangyenbakery.repository.PreOrderRepository;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.PaymentTransactionService;
import com.example.hoangyenbakery.service.WarehouseService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.example.hoangyenbakery.entity.enums.DepositStatus.NOT_PAID;
import static com.example.hoangyenbakery.entity.enums.DepositStatus.PAYMENT_PAID;
import static com.example.hoangyenbakery.entity.enums.OrderStatus.DONE;
import static com.example.hoangyenbakery.entity.enums.OrderStatus.WAITING_PAYMENT;
import static com.example.hoangyenbakery.entity.enums.PaymenMethod.BANK_TRANSFER;
import static com.example.hoangyenbakery.entity.enums.PaymentStatus.SUCCESS;
import static com.example.hoangyenbakery.entity.enums.PreOrderStatus.PAID;
import static com.example.hoangyenbakery.entity.enums.PreOrderStatus.READY;
import static com.example.hoangyenbakery.entity.enums.TransactionType.DEPOSIT;
import static javax.management.remote.JMXConnectionNotification.FAILED;

@Service
@RequiredArgsConstructor
public class PaymentTransactionServiceImpl implements PaymentTransactionService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderRepository orderRepository;
    private final PreOrderRepository preOrderRepository;
    private final EmployeeRepository employeeRepository;

    private final WarehouseService warehouseService;
    private final GeneralService generalService;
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

//    @Override
//    @Transactional
//    public ServiceResult<PaymentTransaction> successPaymentTransaction(String orderCode){
//        if(orderCode == null)
//            throw new RequestNullException("Payment transaction data cannot be null");
//        PaymentTransaction transaction = paymentTransactionRepository.findByReferenceNoAndIsDeletedFalse(orderCode);
//        if(transaction == null)
//            throw new RequestNullException("Payment transaction not found");
//        transaction.setStatus(String.valueOf(SUCCESS));
//        PaymentTransaction response = paymentTransactionRepository.save(transaction);
//        Order order = orderRepository.findByOrderIdAndStatus(transaction.getOrderId(), String.valueOf(WAITING_PAYMENT)).orElse(null);
//        if(order == null)
//            throw new RequestNullException("Order not found");
//        order.setStatus(String.valueOf(DONE));
//        order.setUpdatedAt(LocalDateTime.now());
//        orderRepository.save(order);
//        if(order.getCustomerId() != null){
//            customerService.updateCustomerAfterPayment(order.getCustomerId(), order);
//        }
//        Boolean updateWarehouse = warehouseService.updateWarehouseByOrderId(order.getOrderId());
//        if(!updateWarehouse)
//            throw new RequestNullException("Warehouse not found");
//        return ServiceResult.success(response, "Update payment transaction successfully");
//
//    }

    @Transactional
    public ServiceResult<PaymentTransaction> successPaymentTransaction(String orderCode) {
        if (orderCode == null)
            throw new RequestNullException("Payment transaction data cannot be null");
        PaymentTransaction transaction = paymentTransactionRepository.findByReferenceNoAndIsDeletedFalse(orderCode);
        if (transaction == null)
            throw new RequestNullException("Payment transaction not found");
        transaction.setStatus(String.valueOf(SUCCESS));
        PaymentTransaction response = paymentTransactionRepository.save(transaction);
        User currentUser = generalService.getCurrentUser();
        // For Order
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        if (transaction.getOrderId() != null) {
            Order order = orderRepository.findByOrderIdAndStatus(transaction.getOrderId(), String.valueOf(WAITING_PAYMENT)).orElse(null);
            if (order == null)
                throw new RequestNullException("Order not found");
            order.setStatus(String.valueOf(DONE));
            order.setPaymentMethod(String.valueOf(BANK_TRANSFER));
            order.setUpdatedAt(LocalDateTime.now());
            order.setPaidTime(LocalDateTime.now());
            orderRepository.save(order);
            if (order.getCustomerId() != null) {
                customerService.updateCustomerAfterPayment(order.getCustomerId(), order.getDiscountAmount(), order, null);
            }
            Boolean updateWarehouse = warehouseService.updateWarehouseByOrderId(order.getOrderId());
            if (!updateWarehouse)
                throw new RequestNullException("Warehouse not found");
        }
        // For Preorder
        if (transaction.getPreorderId() != null) {
            if (transaction.getTransactionType().equals(String.valueOf(DEPOSIT))) {
                PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndIsDeletedIsFalse(
                        transaction.getPreorderId(),
                        employee.getBranchId()
                ).orElse(null);
                if(preOrder != null && preOrder.getDepositStatus().equals(String.valueOf(NOT_PAID))) {
                    preOrder.setDepositStatus(String.valueOf(PAYMENT_PAID));
                    preOrder.setPaidDepositTime(LocalDateTime.now());
                    preOrder.setUpdatedAt(LocalDateTime.now());
                    preOrderRepository.save(preOrder);

                    return ServiceResult.success(response, "Update payment transaction successfully");
                }
            } else {
                PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndStatusAndIsDeletedIsFalse(
                        transaction.getPreorderId(),
                        employee.getBranchId(),
                        String.valueOf(READY)
                ).orElse(null);
                if (preOrder == null)
                    throw new RequestNullException("PreOrder not found");
                preOrder.setStatus(String.valueOf(PAID));
                preOrder.setPaymentMethod(String.valueOf(BANK_TRANSFER));
                preOrder.setPaidTime(LocalDateTime.now());
                preOrder.setUpdatedAt(LocalDateTime.now());
                preOrderRepository.save(preOrder);
                if (preOrder.getCustomerId() != null) {
                    customerService.updateCustomerAfterPayment(preOrder.getCustomerId(), preOrder.getDiscountAmount(), null, preOrder);
                }
                Boolean updateWarehouse = warehouseService.updateWarehouseByPreOrderId(preOrder.getPreorderId());
                if (!updateWarehouse)
                    throw new RequestNullException("Warehouse not found");
            }
        }
        return ServiceResult.success(response, "Update payment transaction successfully");
    }

    @Override
    @Transactional
    public ServiceResult<PaymentTransaction> failedPaymentTransaction(String orderCode, String reason){
        if(orderCode == null)
            throw new RequestNullException("Payment transaction data cannot be null");
        PaymentTransaction transaction = paymentTransactionRepository.findByReferenceNoAndIsDeletedFalse(orderCode);
        if(transaction == null)
            throw new RequestNullException("Payment transaction not found");
        transaction.setStatus(FAILED);
        transaction.setNote(reason);
        transaction.setUpdatedAt(LocalDateTime.now());
        PaymentTransaction response = paymentTransactionRepository.save(transaction);
        return ServiceResult.success(response, "Update payment transaction successfully");

    }


}
