package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByCustomerIdAndStatusAndIsDeletedFalse(Long customerId, String Status);

    Optional<Order> findByOrderIdAndStatus(Long orderId, String Status);

    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
            o.orderId,
            o.customerId,
            o.orderDate,
            o.status,
            o.promotionId,
            o.branchId,
            o.totalAmount,
            o.discountAmount,
            o.netAmount,
            o.paymentMethod,
            o.posSyncStatus,
            o.createdAt,
            o.updatedAt,
            o.isDeleted
        )
        FROM Order o
        WHERE (:status IS NULL OR o.status = :status)
          AND o.isDeleted = false
        ORDER BY o.createdAt DESC
    """)
    Optional<OrderResponse> findOrdersByStatus(
            @Param("status") String status
    );

    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
            o.orderId,
            o.customerId,
            o.orderDate,
            o.status,
            o.promotionId,
            o.branchId,
            o.totalAmount,
            o.discountAmount,
            o.netAmount,
            o.paymentMethod,
            o.posSyncStatus,
            o.createdAt,
            o.updatedAt,
            o.isDeleted
        )
        FROM Order o
        ORDER BY o.createdAt DESC
    """)
    Page<OrderResponse> getListOrder(Pageable pageable);

    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
            o.orderId,
            o.customerId,
            o.orderDate,
            o.status,
            o.promotionId,
            o.branchId,
            o.totalAmount,
            o.discountAmount,
            o.netAmount,
            o.paymentMethod,
            o.posSyncStatus,
            o.createdAt,
            o.updatedAt,
            o.isDeleted
        )
        FROM Order o
        WHERE (:customerId IS NULL OR o.customerId = :customerId)
          AND o.isDeleted = false
        ORDER BY o.createdAt DESC
    """)
    Page<OrderResponse> getOrdersByCustomerId(
            @Param("customerId") Long customerId,
            Pageable pageable
    );
}
