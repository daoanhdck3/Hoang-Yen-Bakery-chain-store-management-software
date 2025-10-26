package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.*;
import com.example.hoangyenbakery.service.OrderService;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<ApiResponse<AddToCartResponse>> addToCart(@RequestBody AddToCartRequest  request) {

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

}
