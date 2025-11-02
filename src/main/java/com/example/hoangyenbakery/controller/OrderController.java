package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.*;
import com.example.hoangyenbakery.entity.dto.response.order.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import com.example.hoangyenbakery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

@RestController
@RequestMapping("/pos/cart")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<AddToCartResponse>> addToCart(@RequestBody AddToCartRequest request) {

        ServiceResult<AddToCartResponse> result = orderService.addToCart(request);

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
    public ResponseEntity<ApiResponse<String>> successPayment() {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(null, "Payment successful"));
    }

    @GetMapping("/failed")
    public ResponseEntity<ApiResponse<String>> failedPayment() {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(null, "Payment successful"));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrderList(@PathVariable("status") String status,
                                                                         @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                                                                         Pageable pageable) {
        ServiceResult<Page<OrderResponse>> result;
        if (status == null) {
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
