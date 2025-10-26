package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

public interface OrderService {

    ServiceResult<AddToCartResponse> addToCart(AddToCartRequest  request);

    ServiceResult<CartResponse> showCart(Long customerId);

    ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId);
}
