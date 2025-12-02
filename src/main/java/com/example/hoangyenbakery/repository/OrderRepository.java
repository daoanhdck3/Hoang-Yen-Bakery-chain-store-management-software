package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.dto.response.order.OrderDashboardResponse;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(Long orderId);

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
    Page<OrderResponse> findOrdersByStatus(
            @Param("status") String status,
            Pageable pageable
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
                JOIN Customer c ON o.customerId = c.customerId
                WHERE (LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))
                       OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))
                ORDER BY o.createdAt DESC
            """)
    Page<OrderResponse> searchListOrder(@Param("search") String search, Pageable pageable);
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
    WHERE (:minPrice IS NULL OR o.totalAmount >= :minPrice)
      AND (:maxPrice IS NULL OR o.totalAmount <= :maxPrice)
    ORDER BY o.createdAt DESC
""")
    Page<OrderResponse> searchListOrderByPriceRange(
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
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
                WHERE (:customerId IS NULL OR o.customerId = :customerId)
                  AND o.isDeleted = false
                ORDER BY o.createdAt DESC
            """)
    Page<OrderResponse> getOrdersByCustomerId(
            @Param("customerId") Long customerId,
            Pageable pageable
    );

    @Query(value = """
                SELECT
                    -- Orders count per day
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 1 DAY THEN 1 ELSE 0 END), 0) AS ordersPerDay1,
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 2 DAY THEN 1 ELSE 0 END), 0) AS ordersPerDay2,
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 3 DAY THEN 1 ELSE 0 END), 0) AS ordersPerDay3,
            
                    -- Orders count per week and month
                    COALESCE(SUM(CASE WHEN YEARWEEK(o.created_at, 1) = YEARWEEK(CURDATE(), 1) THEN 1 ELSE 0 END), 0) AS ordersPerWeek,
                    COALESCE(SUM(CASE WHEN YEAR(o.created_at) = YEAR(CURDATE()) AND MONTH(o.created_at) = MONTH(CURDATE()) THEN 1 ELSE 0 END), 0) AS ordersPerMonth,
            
                    -- Total amount per day
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 1 DAY THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay1,
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 2 DAY THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay2,
                    COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURDATE() - INTERVAL 3 DAY THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay3,
            
                    -- Total amount per week and month
                    COALESCE(SUM(CASE WHEN YEARWEEK(o.created_at, 1) = YEARWEEK(CURDATE(), 1) THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerWeek,
                    COALESCE(SUM(CASE WHEN YEAR(o.created_at) = YEAR(CURDATE()) AND MONTH(o.created_at) = MONTH(CURDATE()) THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerMonth
            
                FROM orders o
                WHERE o.branchId = :branchId
                    AND o.is_deleted = FALSE
            """, nativeQuery = true)
    OrderDashboardResponse getOrderDashboardData(@Param("branchId") Long branchId);

    @Query("""
    SELECT o
    FROM Order o
    WHERE o.status = :status
      AND o.createdAt >= :startOfDay
      AND o.createdAt < :startOfNextDay
""")
    List<Order> findOrdersByStatusAndCreatedAtBetweenExclusive(
            @Param("status") String status,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay);

    List<Order> findByBranchIdAndOrderDateAfterAndIsDeletedFalse(Long branchId, LocalDateTime startDate);

}
