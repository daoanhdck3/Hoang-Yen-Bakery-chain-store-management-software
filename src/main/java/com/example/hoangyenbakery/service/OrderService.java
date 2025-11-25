package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.order.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.order.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.order.OrderDashboardResponse;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {

    ServiceResult<AddToCartResponse> addToCart(AddToCartRequest request);

    ServiceResult<AddToCartResponse> payOfflineSuccess(Long orderId);

    ServiceResult<CartResponse> showCart(Long orderId);

    ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId);

    ServiceResult<Page<OrderResponse>> getOrderList(Pageable pageable);

    ServiceResult<Order> verifyPayment(Long orderId);

    ServiceResult<Page<OrderResponse>> searchOrderList(String search, Pageable pageable);

    ServiceResult<Page<OrderResponse>> searchListOrderByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    ServiceResult<Page<OrderResponse>> getOrdersByCustomerId(Long customerId,Pageable pageable);

    ServiceResult<OrderDashboardResponse> getOrderDashboard();

    ServiceResult<Page<OrderResponse>> getOrdersByStatus(String status, Pageable pageable);

    ServiceResult<List<Order>> getOrdersByDoneToday();
}
