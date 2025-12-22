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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(Long orderId);

    Optional<Order> findByCustomerIdAndStatusAndIsDeletedFalse(Long customerId, String Status);

    Optional<Order> findByOrderIdAndStatus(Long orderId, String Status);

    Optional<Order> findByOrderIdAndBranchIdAndStatusAndIsDeletedFalse(Long orderId, Long branchId, String status);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
        o.orderId,
        o.customerId,
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    JOIN Employee e ON o.employeeId = e.employeeId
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
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    LEFT JOIN Customer c ON o.customerId = c.customerId
    JOIN Employee e ON o.employeeId = e.employeeId
                ORDER BY o.createdAt DESC
            """)
    Page<OrderResponse> getListOrder(Pageable pageable);

    @Query("""
                SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
        o.orderId,
        o.customerId,
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    JOIN Employee e ON o.employeeId = e.employeeId
                WHERE (LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%'))
                       OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))
                ORDER BY o.createdAt DESC
            """)
    Page<OrderResponse> searchListOrder(@Param("search") String search, Pageable pageable);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
        o.orderId,
        o.customerId,
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    JOIN Employee e ON o.employeeId = e.employeeId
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
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    JOIN Employee e ON o.employeeId = e.employeeId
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
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '1 day' THEN 1 ELSE 0 END), 0) AS ordersPerDay1,
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '2 day' THEN 1 ELSE 0 END), 0) AS ordersPerDay2,
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '3 day' THEN 1 ELSE 0 END), 0) AS ordersPerDay3,

            -- Orders count per current week
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('week', o.created_at) = DATE_TRUNC('week', CURRENT_DATE) 
                THEN 1 ELSE 0 END), 0) AS ordersPerWeek,

            -- Orders count per current month
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('month', o.created_at) = DATE_TRUNC('month', CURRENT_DATE) 
                THEN 1 ELSE 0 END), 0) AS ordersPerMonth,

            -- Total amount per day
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '1 day' THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay1,
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '2 day' THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay2,
            COALESCE(SUM(CASE WHEN DATE(o.created_at) = CURRENT_DATE - INTERVAL '3 day' THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerDay3,

            -- Total amount per current week
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('week', o.created_at) = DATE_TRUNC('week', CURRENT_DATE) 
                THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerWeek,

            -- Total amount per current month
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('month', o.created_at) = DATE_TRUNC('month', CURRENT_DATE) 
                THEN o.total_amount ELSE 0 END), 0) AS totalAmountPerMonth

        FROM orders o
        WHERE (:branchId IS NULL OR o.branch_id = :branchId)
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

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.order.OrderResponse(
        o.orderId,
        o.customerId,
        c.fullName,
        c.phone,
        e.employeeId,
        e.fullName,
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
    JOIN Employee e ON o.employeeId = e.employeeId
    WHERE (:orderId IS NULL OR CAST(o.orderId AS string) LIKE %:orderId%)
      AND (:phone IS NULL OR c.phone LIKE %:phone%)
      AND (:status IS NULL OR :status = 'ALL' OR o.status = :status)
      AND (:startDate IS NULL OR o.createdAt >= :startDate)
      AND (:endDate IS NULL OR o.createdAt <= :endDate)
    """)
    Page<OrderResponse> searchOrders(
            @Param("orderId") Long orderId,
            @Param("phone") String phone,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    @Query("""
    SELECT COALESCE(SUM(o.totalAmount), 0)
    FROM Order o
    WHERE o.branchId = :branchId
      AND o.paidTime BETWEEN :startTime AND :endTime
      AND o.paymentMethod = 'CASH'
      AND o.status = 'DONE'
""")
    BigDecimal getTotalCashOrder(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COALESCE(SUM(o.totalAmount), 0)
    FROM Order o
    WHERE o.branchId = :branchId
      AND o.paidTime BETWEEN :startTime AND :endTime
      AND o.paymentMethod = 'TRANSFER'
      AND o.status = 'DONE'
""")
    BigDecimal getTotalTransferOrder(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COUNT(o)
    FROM Order o
    WHERE o.branchId = :branchId
      AND o.paidTime BETWEEN :startTime AND :endTime
""")
    Integer countByTimeRange(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // for dashboard

    @Query("""
SELECT COALESCE(SUM(o.netAmount), 0)
FROM Order o
WHERE (:branchId IS NULL OR o.branchId = :branchId)
  AND o.paidTime BETWEEN :start AND :end
  AND o.isDeleted = false
""")
    BigDecimal sumOrderAmount(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
SELECT COUNT(o)
FROM Order o
WHERE (:branchId IS NULL OR o.branchId = :branchId)
  AND o.paidTime BETWEEN :start AND :end
  AND o.isDeleted = false
""")
    Integer countOrders(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
