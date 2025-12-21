package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.response.order.*;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface OrderService {

    ServiceResult<AddToCartResponse> addToCart(AddToCartRequest request);

    ServiceResult<AddToCartResponse> payOfflineSuccess(Long orderId, boolean loyalty);

    ServiceResult<CartResponse> showCart(Long orderId);

    ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId, boolean loyalty, boolean orderPreorder, boolean depositPreorder);

    ServiceResult<Page<OrderResponse>> getOrderList(Pageable pageable);

    ServiceResult<Order> verifyPayment(Long orderId);

    ServiceResult<Page<OrderResponse>> searchOrderList(String search, Pageable pageable);

    ServiceResult<Page<OrderResponse>> searchListOrderByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    ServiceResult<Page<OrderResponse>> getOrdersByCustomerId(Long customerId,Pageable pageable);

    ServiceResult<DashboardResponse> getOrderDashboard();

    ServiceResult<Page<OrderResponse>> getOrdersByStatus(String status, Pageable pageable);

    ServiceResult<List<Order>> getOrdersByDoneToday();

    ServiceResult<Page<OrderResponse>> searchOrders(
            Long orderId,
            String phone,
            String status,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    ServiceResult<?> getOrderDashboardByBranch(
            boolean branch,
            LocalDate startDate,
            LocalDate endDate
    );
}
