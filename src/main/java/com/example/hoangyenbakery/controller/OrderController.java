package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.PaymentTransaction;
import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.*;
import com.example.hoangyenbakery.entity.dto.response.order.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import com.example.hoangyenbakery.service.OrderService;
import com.example.hoangyenbakery.service.PaymentTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

import java.math.BigDecimal;

@RestController
@RequestMapping("/pos/cart")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentTransactionService paymentTransactionService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<AddToCartResponse>> addToCart(@RequestBody AddToCartRequest request) {

        ServiceResult<AddToCartResponse> result = orderService.addToCart(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/pay-off/{orderId}")
    public ResponseEntity<ApiResponse<AddToCartResponse>> payOffline(@PathVariable Long orderId) {

        ServiceResult<AddToCartResponse> result = orderService.payOfflineSuccess(orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/payment/{orderId}")
    public ResponseEntity<ApiResponse<CreatePaymentLinkResponse>> addToCart(@PathVariable Long orderId) {

        ServiceResult<CreatePaymentLinkResponse> result = orderService.createPaymentLink(orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/view/{orderId}")
    public ResponseEntity<ApiResponse<CartResponse>> showCart(@PathVariable("orderId") Long orderId) {
        ServiceResult<CartResponse> result = orderService.showCart(orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/success")
    public ResponseEntity<ApiResponse<?>> successPayment(
            @RequestParam("orderCode") String orderCode,
            @RequestParam("status") String status,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "transactionId", required = false) String transactionId,
            @RequestParam(value = "signature", required = false) String signature) {
        ServiceResult<PaymentTransaction> result = paymentTransactionService.successPaymentTransaction(orderCode);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/failed")
    public ResponseEntity<ApiResponse<?>> failedPayment(
            @RequestParam("orderCode") String orderCode,
            @RequestParam("status") String status,
            @RequestParam(value = "reason", required = false) String reason) {

        ServiceResult<PaymentTransaction> result = paymentTransactionService.failedPaymentTransaction(orderCode, reason);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/verify-payment/{orderId}")
    public ResponseEntity<ApiResponse<?>> verifyPayment(@PathVariable("orderId") Long orderId) {
        ServiceResult<Order> result = orderService.verifyPayment(orderId);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));

    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrderList(
            //@RequestParam("status") String status,
            @RequestParam(value = "status", required = false) String status,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
            Pageable pageable) {

        ServiceResult<Page<OrderResponse>> result;
       // if (status == null) {
        if (status == null || status.isEmpty() || status.equalsIgnoreCase("ALL")) {
            result = orderService.getOrderList(pageable);
        } else {
            result = orderService.getOrdersByStatus(status, pageable);
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/order/{customerId}")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrdersByCustomerId(@PathVariable("customerId") Long customerId,
                                                                                  @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                                                                                  Pageable pageable) {
        ServiceResult<Page<OrderResponse>> result = orderService.getOrdersByCustomerId(customerId, pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

}
