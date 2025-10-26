package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.OrderDetail;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.request.ProductCartRequest;
import com.example.hoangyenbakery.entity.dto.response.AddToCartResponse;
import com.example.hoangyenbakery.entity.dto.response.CartItemResponse;
import com.example.hoangyenbakery.entity.dto.response.CartResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.repository.OrderDetailRepository;
import com.example.hoangyenbakery.repository.OrderRepository;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.repository.WarehouseRepository;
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
    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional
    public ServiceResult<AddToCartResponse> addToCart(AddToCartRequest request) {
        if (request == null || request.getDetail() == null || request.getDetail().isEmpty()) {
            return new ServiceResult<>(false, "Cart items cannot be empty", null);
        }

        Long customerId = request.getCustomerId();
        Order order = orderRepository.findByCustomerIdAndStatusAndIsDeletedFalse(customerId, "PENDING")
                .orElseGet(() -> {
                    Order newOrder = new Order();
                    newOrder.setCustomerId(customerId);
                    newOrder.setBranchId(request.getBranchId());
                    newOrder.setStatus("PENDING");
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

        return new ServiceResult<>(true, "", response);
    }


    @Override
    @Transactional
    public ServiceResult<CartResponse> showCart(Long orderId) {
        Order order = orderRepository.findByOrderIdAndStatus(orderId, "PENDING") .orElse(null);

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
}
