package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.order.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

public interface OrderService {

    ServiceResult<AddToCartResponse> addToCart(AddToCartRequest  request);

    ServiceResult<CartResponse> showCart(Long orderId);

    ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId);

    ServiceResult<Page<OrderResponse>> getOrderList(Pageable pageable);

    ServiceResult<Page<OrderResponse>> getOrdersByCustomerId(Long customerId,Pageable pageable);
}
