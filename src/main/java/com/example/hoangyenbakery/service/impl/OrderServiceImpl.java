package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Customer;
import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.OrderDetail;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.request.ProductCartRequest;
import com.example.hoangyenbakery.entity.dto.response.order.*;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.hoangyenbakery.entity.enums.OrderStatus.PENDING;
import static com.example.hoangyenbakery.entity.enums.OrderStatus.WAITING_PAYMENT;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;

    private final PayOS payOS;

    private final String returnUrl = "http://localhost:8080/pos/cart/success";
    private final String cancelUrl = "http://localhost:8080/pos/cart/failed";

    @Override
    @Transactional
    public ServiceResult<AddToCartResponse> addToCart(AddToCartRequest request) {
        if (request == null || request.getDetail() == null || request.getDetail().isEmpty()) {
            return new ServiceResult<>(false, "Cart items cannot be empty", null);
        }

        Long customerId = request.getCustomerId();
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if(customer == null) {
            return new ServiceResult<>(false, "Customer not found", null);
        }

        Order order = orderRepository.findByCustomerIdAndStatusAndIsDeletedFalse(customerId, String.valueOf(PENDING))
                .orElseGet(() -> {
                    Order newOrder = new Order();
                    newOrder.setCustomerId(customerId);
                    newOrder.setBranchId(request.getBranchId());
                    newOrder.setStatus(String.valueOf(PENDING));
                    newOrder.setTotalAmount(BigDecimal.ZERO);
                    newOrder.setNetAmount(BigDecimal.ZERO);
                    return orderRepository.save(newOrder);
                });

        Long branchId = request.getBranchId();

        for (ProductCartRequest item : request.getDetail()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

            boolean existsInBranch = warehouseRepository.existsByProductIdAndBranchIdAndIsDeletedFalse(product.getProductId(), branchId);

            if (!existsInBranch) {
                return new ServiceResult<>(false, "Product " + product.getProductName() + " is not available in this branch", null);
            }

            Optional<OrderDetail> existingDetailOpt = orderDetailRepository
                    .findByOrderIdAndProductIdAndIsDeletedFalse(order.getOrderId(), item.getProductId());

            OrderDetail detail;
            if (existingDetailOpt.isPresent()) {
                detail = existingDetailOpt.get();
                detail.setQuantity(detail.getQuantity().add(item.getQuantity()));
            } else {
                detail = new OrderDetail();
                detail.setOrderId(order.getOrderId());
                detail.setProductId(item.getProductId());
                detail.setQuantity(item.getQuantity());
                detail.setUnitPrice(product.getPrice());
            }

            orderDetailRepository.save(detail);
        }

        BigDecimal total = orderDetailRepository.calculateTotalAmount(order.getOrderId());
        order.setTotalAmount(total);
        order.setNetAmount(total.subtract(
                order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO
        ));
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        AddToCartResponse response = new AddToCartResponse();
        response.setOrderId(order.getOrderId());
        response.setMessage("Products added to cart successfully");
        response.setOrderDate(order.getOrderDate());
        response.setStatus(order.getStatus());
        response.setTotalAmount(total);
        response.setBranchId(request.getBranchId());
        response.setCustomerId(request.getCustomerId());
        response.setPaymentMethod(request.getPaymentMethod());
        List<OrderDetail> orderDetails = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(order.getOrderId());
        List<CartItemResponse> itemResponses = new ArrayList<>();
        for (OrderDetail detail : orderDetails) {
            Product product = productRepository.findById(detail.getProductId()).orElse(null);
            if (product == null) continue;

            CartItemResponse itemResponse = new CartItemResponse();
            itemResponse.setProductId(product.getProductId());
            itemResponse.setProductName(product.getProductName());
            itemResponse.setQuantity(detail.getQuantity());
            itemResponse.setUnitPrice(detail.getUnitPrice());
            itemResponse.setSubtotal(detail.getUnitPrice().multiply(detail.getQuantity()));
            itemResponses.add(itemResponse);
        }


        return new ServiceResult<>(true, "", response);
    }

    @Override
    @Transactional
    public ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId) {
        try {
            Order order = orderRepository.findByOrderIdAndStatus(orderId, String.valueOf(PENDING)).orElse(null);
            assert order != null;
            long amount = order.getTotalAmount().longValue();

            long orderCode = System.currentTimeMillis() / 1000;
            String productName = "Thanh toán đơn hàng #" + order.getOrderId();

            PaymentLinkItem item = PaymentLinkItem.builder()
                    .name(productName)
                    .quantity(1)
                    .price(amount)
                    .build();

            CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                    .orderCode(orderCode)
                    .description("Order " + order.getOrderId() + " - KH " + order.getCustomerId())
                    .amount(amount)
                    .item(item)
                    .returnUrl(returnUrl)
                    .cancelUrl(cancelUrl)
                    .build();

            CreatePaymentLinkResponse data = payOS.paymentRequests().create(paymentData);
            order.setStatus(String.valueOf(WAITING_PAYMENT));
            orderRepository.save(order);
            return new ServiceResult<>(true, "Payment link created successfully", data);

        } catch (Exception e) {
            e.printStackTrace();
            return new ServiceResult<>(false, "Fail to create payment link", null);
        }
    }

    @Override
    @Transactional
    public ServiceResult<CartResponse> showCart(Long orderId) {
        Order order = orderRepository.findByOrderIdAndStatus(orderId, "PENDING").orElse(null);

        if (order == null) {
            CartResponse emptyCart = CartResponse.builder()
                    .items(Collections.emptyList())
                    .totalAmount(BigDecimal.ZERO)
                    .discountAmount(BigDecimal.ZERO)
                    .netAmount(BigDecimal.ZERO)
                    .status("EMPTY")
                    .build();
            return new ServiceResult<>(false, "", emptyCart);
        }

        List<OrderDetail> details = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(order.getOrderId());

        List<CartItemResponse> itemResponses = details.stream().map(detail -> {
            Product product = productRepository.findById(detail.getProductId()).orElse(null);
            return CartItemResponse.builder()
                    .productId(detail.getProductId())
                    .productName(product != null ? product.getProductName() : "Unknown Product")
                    .quantity(detail.getQuantity())
                    .unitPrice(detail.getUnitPrice())
                    .subtotal(detail.getSubtotal())
                    .build();
        }).collect(Collectors.toList());

        CartResponse cartResponse = CartResponse.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .netAmount(order.getNetAmount())
                .items(itemResponses)
                .build();

        return new ServiceResult<>(true, "", cartResponse);
    }

    @Override
    public ServiceResult<Page<OrderResponse>> getOrderList(Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.getListOrder(pageable);
        if(orders.isEmpty()) return new ServiceResult<>(false, "Order list is empty", null);
        return new ServiceResult<>(true, "Fetched orders successfully", orders);
    }

    @Override
    public ServiceResult<Page<OrderResponse>> searchOrderList(String search, Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.getListOrder(pageable);
        if(orders.isEmpty()) return new ServiceResult<>(false, "Order list is empty", null);
        return new ServiceResult<>(true, "Fetched orders successfully", orders);
    }

    @Override
    public ServiceResult<Page<OrderResponse>> searchListOrderByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.searchListOrderByPriceRange(minPrice, maxPrice, pageable);
        if(orders.isEmpty()) return new ServiceResult<>(false, "Order list is empty", null);
        return new ServiceResult<>(true, "Fetched orders successfully", orders);
    }
    @Override
    public ServiceResult<Page<OrderResponse>> getOrdersByCustomerId(Long customerId, Pageable pageable){
        Page<OrderResponse> orders = orderRepository.getOrdersByCustomerId(customerId, pageable);
        if(orders.isEmpty()) return new ServiceResult<>(false, "Order list is empty", null);
        return new ServiceResult<>(true, "orders successfully", orders);
    }

    @Override
    public ServiceResult<OrderDashboardResponse> getOrderDashboard() {
        OrderDashboardResponse response = orderRepository.getOrderDashboardData();
        return new ServiceResult<>(true, "Dashboard statistics fetched successfully", response);
    }

    @Override
    public ServiceResult<Page<OrderResponse>> getOrdersByStatus(String status, Pageable pageable) {
        Page<OrderResponse> response = orderRepository.findOrdersByStatus(status, pageable);
        return new ServiceResult<>(true, "orders fetched successfully", response);
    }
}
