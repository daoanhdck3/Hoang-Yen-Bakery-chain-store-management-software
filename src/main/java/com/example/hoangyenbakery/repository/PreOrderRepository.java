package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrder;
import com.example.hoangyenbakery.entity.dto.response.order.PreorderDashboardResponse;
import com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PreOrderRepository extends JpaRepository<PreOrder, Long> {

    Optional<PreOrder> findByPreorderId(Long id);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse(
        o.preorderId,
        o.preorderNumber,
        o.customerId,
        c.fullName,
        o.branchId,
        b.branchName,
        o.deliveryDate,
        o.deliveryTime,
        o.note,
        o.promotionId,
        o.totalAmount,
        o.discountAmount,
        o.depositAmount,
        o.netAmount,
        o.depositStatus,
        o.status,
        o.shipAddress,
        o.shipPhone,
        o.paymentMethod,
        o.createdAt,
        o.updatedAt,
        o.isDeleted
    )
    FROM PreOrder o
    JOIN Customer c ON o.customerId = c.customerId
    JOIN Branch b ON o.branchId = b.branchId
    WHERE (:branchId IS NULL OR o.branchId = :branchId)
      AND o.isDeleted = false
    ORDER BY o.createdAt DESC
""")
    Page<PreOrderResponse> findAllByIsDeletedIsFalseAndBranchId(Pageable pageable, Long branchId);

    Optional<PreOrder> findByPreorderIdAndBranchIdAndStatusAndIsDeletedIsFalse(Long preOrderId, Long branchId, String status);
    Optional<PreOrder> findByPreorderIdAndBranchIdAndDepositStatusAndIsDeletedIsFalse(Long preOrderId, Long branchId, String status);
    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse(
        o.preorderId,
        o.preorderNumber,
        o.customerId,
        c.fullName,
        o.branchId,
        b.branchName,
        o.deliveryDate,
        o.deliveryTime,
        o.note,
        o.promotionId,
        o.totalAmount,
        o.discountAmount,
        o.depositAmount,
        o.netAmount,
        o.depositStatus,
        o.status,
        o.shipAddress,
        o.shipPhone,
        o.paymentMethod,
        o.createdAt,
        o.updatedAt,
        o.isDeleted
    )
    FROM PreOrder o
    JOIN Customer c ON o.customerId = c.customerId
    JOIN Branch b ON o.branchId = b.branchId
    ORDER BY o.createdAt DESC
""")
    Page<PreOrderResponse> findAllByIsDeletedIsFalse(Pageable pageable);

    Optional<PreOrder> findByPreorderIdAndBranchIdAndIsDeletedIsFalse(Long preorderId, Long branchId);

    @Query(value = "SELECT nextval('preorder_seq')", nativeQuery = true)
    Long getNextPreorderSeq();

    List<PreOrder> findAllByPreorderIdIn(Collection<Long> preorderIds);

    Optional<PreOrder> findByPreorderIdAndBranchIdAndStatus(Long preorderId, Long branchId, String status);

    @Query(value = """
        SELECT
            -- Count per day (1, 2, 3 days ago)
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '1 day' THEN 1 ELSE 0 END), 0) AS preordersPerDay1,
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '2 day' THEN 1 ELSE 0 END), 0) AS preordersPerDay2,
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '3 day' THEN 1 ELSE 0 END), 0) AS preordersPerDay3,

            -- Count per current week
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('week', p.created_at) = DATE_TRUNC('week', CURRENT_DATE) 
                THEN 1 ELSE 0 END), 0) AS preordersPerWeek,

            -- Count per current month
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('month', p.created_at) = DATE_TRUNC('month', CURRENT_DATE) 
                THEN 1 ELSE 0 END), 0) AS preordersPerMonth,

            -- Total amount per day
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '1 day' THEN p.total_amount ELSE 0 END), 0) AS totalAmountPerDay1,
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '2 day' THEN p.total_amount ELSE 0 END), 0) AS totalAmountPerDay2,
            COALESCE(SUM(CASE WHEN DATE(p.created_at) = CURRENT_DATE - INTERVAL '3 day' THEN p.total_amount ELSE 0 END), 0) AS totalAmountPerDay3,

            -- Total amount per week
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('week', p.created_at) = DATE_TRUNC('week', CURRENT_DATE)
                THEN p.total_amount ELSE 0 END), 0) AS totalAmountPerWeek,

            -- Total amount per month
            COALESCE(SUM(CASE 
                WHEN DATE_TRUNC('month', p.created_at) = DATE_TRUNC('month', CURRENT_DATE)
                THEN p.total_amount ELSE 0 END), 0) AS totalAmountPerMonth

        FROM preorders p
        WHERE p.branch_id = :branchId
          AND p.is_deleted = FALSE
        """, nativeQuery = true)
    PreorderDashboardResponse getPreorderDashboardData(@Param("branchId") Long branchId);


    Page<PreOrder> findByDeliveryDate(LocalDate deliveryDate, Pageable pageable);

    @Query("""
    SELECT COALESCE(SUM(p.depositAmount), 0)
    FROM PreOrder p
    WHERE p.branchId = :branchId
      AND (
            p.createdAt BETWEEN :startTime AND :endTime
            OR p.paidDepositTime BETWEEN :startTime AND :endTime
          )
      AND p.paymentMethod = 'CASH'
      AND (p.status = 'READY' OR p.status = 'PENDING_READY')
""")
    BigDecimal getTotalCashPreorderDeposit(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COALESCE(SUM(p.netAmount), 0)
    FROM PreOrder p
    WHERE p.branchId = :branchId
      AND (
            p.paidTime BETWEEN :startTime AND :endTime
            OR p.updatedAt BETWEEN :startTime AND :endTime
          )
      AND p.paymentMethod = 'CASH'
      AND p.status = 'PAID'
""")
    BigDecimal getTotalCashPreorderPaid(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COALESCE(SUM(p.totalAmount), 0)
    FROM PreOrder p
    WHERE p.branchId = :branchId
      AND (
            p.createdAt BETWEEN :startTime AND :endTime
            OR p.paidDepositTime BETWEEN :startTime AND :endTime
          )
      AND p.paymentMethod = 'TRANSFER'
      AND (p.status = 'READY' OR p.status = 'PENDING_READY')
""")
    BigDecimal getTotalTransferPreorderDeposit(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COALESCE(SUM(p.totalAmount), 0)
    FROM PreOrder p
    WHERE p.branchId = :branchId
      AND (
            p.createdAt BETWEEN :startTime AND :endTime
            OR p.paidDepositTime BETWEEN :startTime AND :endTime
          )
      AND p.paymentMethod = 'TRANSFER'
      AND p.status = 'PAID'
""")
    BigDecimal getTotalTransferPreorderPaid(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
    SELECT COUNT(p)
    FROM PreOrder p
    WHERE p.branchId = :branchId
      AND (
            p.paidTime BETWEEN :startTime AND :endTime
            OR p.paidDepositTime BETWEEN :startTime AND :endTime
          )
""")
    Integer countByTimeRange(
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // for dashboard
    @Query("""
SELECT COALESCE(SUM(
    CASE
        WHEN p.status = 'PAID'
            THEN p.netAmount
        WHEN p.status <> 'PAID'
         AND p.depositStatus IN ('PAYMENT_PAID', 'CASH_PAID')
            THEN p.depositAmount
        ELSE 0
    END
), 0)
FROM PreOrder p
WHERE (:branchId IS NULL OR p.branchId = :branchId)
  AND (
        p.paidTime BETWEEN :start AND :end
        OR p.paidDepositTime BETWEEN :start AND :end
      )
  AND p.isDeleted = false
""")
    BigDecimal sumPreorderAmount(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
SELECT COUNT(p)
FROM PreOrder p
WHERE (:branchId IS NULL OR p.branchId = :branchId)
  AND (
        p.paidTime BETWEEN :start AND :end
        OR p.paidDepositTime BETWEEN :start AND :end
      )
  AND p.isDeleted = false
""")
    Integer countPreorders(
            @Param("branchId") Long branchId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
