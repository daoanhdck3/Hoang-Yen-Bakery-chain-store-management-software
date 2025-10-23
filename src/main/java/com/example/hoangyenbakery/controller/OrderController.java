package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;
import com.example.hoangyenbakery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pos/cart")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/add")
    public ResponseEntity<AddToCartResponse> addToCart(@RequestBody AddToCartRequest  request) {
        AddToCartResponse response = orderService.addToCart(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/view/{orderId}")
    public ResponseEntity<CartResponse> showCart(@PathVariable("orderId") Long orderId) {
        CartResponse cart = orderService.showCart(orderId);
        return ResponseEntity.ok(cart);
    }

}
