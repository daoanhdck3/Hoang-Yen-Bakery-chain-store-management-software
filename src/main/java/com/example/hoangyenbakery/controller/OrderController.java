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
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.webhooks.WebhookData;

import java.time.LocalDate;

@RestController
@RequestMapping("/cart")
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
    public ResponseEntity<ApiResponse<AddToCartResponse>> payOffline(@PathVariable Long orderId, @RequestBody boolean loyalty) {

        ServiceResult<AddToCartResponse> result = orderService.payOfflineSuccess(orderId, loyalty);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/payment/{orderId}")
    public ResponseEntity<ApiResponse<CreatePaymentLinkResponse>> createLinkPayment(@PathVariable Long orderId,
                                                                                    @RequestParam(defaultValue = "false", required = false) boolean orderPreorder,
                                                                                    @RequestParam(defaultValue = "false", required = false) boolean depositPreorder,
                                                                                    @RequestParam(defaultValue = "false", required = false) boolean loyalty) {

//        ServiceResult<CreatePaymentLinkResponse> result = orderService.createPaymentLink(orderId);
        ServiceResult<CreatePaymentLinkResponse> result =
                orderService.createPaymentLink(orderId,
                        loyalty,
                        orderPreorder,
                        depositPreorder);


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
            @RequestParam("code") String code,
            @RequestParam("orderCode") String orderCode,
            @RequestParam("status") String status) {
        ServiceResult<PaymentTransaction> result = paymentTransactionService.successPaymentTransaction(orderCode);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else return ResponseEntity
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
        } else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PostMapping("/payment/webhook")
    public ResponseEntity<ApiResponse<?>> handleWebhook(@RequestBody WebhookData data) {

        String code = data.getCode();
        String desc = data.getDesc();
        Long orderCode = data.getOrderCode();
        ServiceResult<PaymentTransaction> result;
        if (code.equals("00")) {
            result = paymentTransactionService.successPaymentTransaction(String.valueOf(orderCode));
        } else {
            result = paymentTransactionService.failedPaymentTransaction(String.valueOf(orderCode), desc);
        }

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/verify-payment/{orderId}")
    public ResponseEntity<ApiResponse<?>> verifyPayment(@PathVariable("orderId") Long orderId) {
        ServiceResult<Order> result = orderService.verifyPayment(orderId);
        if (result.isSuccess()) {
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
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "orderId", required = false) Long orderId,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        ServiceResult<Page<OrderResponse>> result;

        if (orderId != null || phone != null || startDate != null || endDate != null ||
                (status != null && !status.equalsIgnoreCase("ALL"))) {

            result = orderService.searchOrders(orderId, phone, status, startDate, endDate, pageable);
        } else {
            result = orderService.getOrderList(pageable);
        }

        return ResponseEntity.ok(
                ApiResponse.success(result.getData(), result.getMessage())
        );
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
