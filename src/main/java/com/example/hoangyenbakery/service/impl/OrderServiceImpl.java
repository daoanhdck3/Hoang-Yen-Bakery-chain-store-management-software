package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.OrderDetail;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.request.ProductCartRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.CartItemResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;
import com.example.hoangyenbakery.repository.OrderDetailRepository;
import com.example.hoangyenbakery.repository.OrderRepository;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public AddToCartResponse addToCart(AddToCartRequest request) {
        if (request == null || request.getDetail() == null || request.getDetail().isEmpty()) {
            throw new IllegalArgumentException("Cart items cannot be empty");
        }

        Long customerId = request.getCustomerId();

        Order order = orderRepository.findByCustomerIdAndStatusAndIsDeletedFalse(customerId, "PENDING")
                .orElseGet(() -> {
                    Order newOrder = new Order();
                    newOrder.setCustomerId(customerId);
                    newOrder.setStatus("PENDING");
                    newOrder.setTotalAmount(BigDecimal.ZERO);
                    newOrder.setNetAmount(BigDecimal.ZERO);
                    return orderRepository.save(newOrder);
                });

        for (ProductCartRequest item : request.getDetail()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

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
        return response;
    }



    @Transactional
    public CartResponse showCart(Long customerId) {
        Order order = orderRepository.findByOrderIdAndStatus(customerId, "PENDING")
                .orElse(null);

        if (order == null) {
            CartResponse emptyCart = new CartResponse();
            emptyCart.setItems(Collections.emptyList());
            emptyCart.setTotalAmount(BigDecimal.ZERO);
            emptyCart.setDiscountAmount(BigDecimal.ZERO);
            emptyCart.setNetAmount(BigDecimal.ZERO);
            emptyCart.setStatus("EMPTY");
            return emptyCart;
        }

        List<OrderDetail> details = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(order.getOrderId());

        List<CartItemResponse> itemResponses = details.stream().map(detail -> {
            Product product = productRepository.findById(detail.getProductId()).orElse(null);
            CartItemResponse item = new CartItemResponse();
            item.setProductId(detail.getProductId());
            item.setProductName(product != null ? product.getProductName() : "Unknown Product");
            item.setQuantity(detail.getQuantity());
            item.setUnitPrice(detail.getUnitPrice());
            item.setSubtotal(detail.getSubtotal());
            return item;
        }).collect(Collectors.toList());

        CartResponse cartResponse = new CartResponse();
        cartResponse.setOrderId(order.getOrderId());
        cartResponse.setOrderDate(order.getOrderDate());
        cartResponse.setStatus(order.getStatus());
        cartResponse.setTotalAmount(order.getTotalAmount());
        cartResponse.setDiscountAmount(order.getDiscountAmount());
        cartResponse.setNetAmount(order.getNetAmount());
        cartResponse.setItems(itemResponses);

        return cartResponse;
    }
}
