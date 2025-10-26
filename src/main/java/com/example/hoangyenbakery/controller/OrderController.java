package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.request.CreatePaymentRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

@RestController
@RequestMapping("/pos/cart")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/add")
    public ServiceResult<AddToCartResponse> addToCart(@RequestBody AddToCartRequest  request) {
        return orderService.addToCart(request);
    }

    @PostMapping("/payment/{orderId}")
    public ServiceResult<CreatePaymentLinkResponse> addToCart(@PathVariable Long orderId) {
        return orderService.createPaymentLink(orderId);
    }

    @GetMapping("/view/{orderId}")
    public ServiceResult<CartResponse> showCart(@PathVariable("orderId") Long orderId) {
        return orderService.showCart(orderId);
    }

}
