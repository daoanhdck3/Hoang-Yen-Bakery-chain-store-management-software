package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;

public interface OrderService {

    AddToCartResponse addToCart(AddToCartRequest request);

    CartResponse showCart(Long customerId);
}
