package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrderDetail;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.PreOrderSendCountShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface PreOrderDetailRepository extends JpaRepository<PreOrderDetail, Long> {
    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq(
            c.branchId,
            c.preorderDetailId,
            c.productCode,
            c.quantity,
            c.note
        )
        FROM PreOrderDetail c 
            join PreOrder p on c.preorderId = p.preorderId 
        WHERE c.isDeleted = false
          AND c.status = :status
          AND p.deliveryTime BETWEEN :shipTimeAt AND :shipTimeEnd
          AND p.deliveryDate = :shipDate
    """)
    Page<PlanDetailReq> findPlanDetailsByStatusAndCreatedAtBetween(
            @Param("status") String status,
            @Param("shipTimeAt") LocalTime shipTimeAt,
            @Param("shipTimeEnd") LocalTime shipTimeEnd,
            @Param("shipDate") LocalDate  shipDate,
            Pageable pageable
    );

    List<PreOrderDetail> findByIsDeletedIsFalseAndBranchIdAndStatus(Long branchId, String status);

    @Query(
            value = """
        SELECT
            b.branch_name,
            DATE(p.created_at) AS order_date,
            CASE
                WHEN p.created_at::time >= '17:00:00' OR p.created_at::time < '11:00:00'
                    THEN 'CA_1'
                WHEN p.created_at::time >= '11:00:00' AND p.created_at::time < '17:00:00'
                    THEN 'CA_2'
                ELSE 'UNKNOWN'
            END AS shift,
            COUNT(*) AS total_orders,
            SUM(pod.quantity) AS total_quantity,
            SUM(pod.subtotal) AS total_amount,
            ARRAY_AGG(pod.preorder_detail_id) AS detail_ids
        FROM preorder_detail pod
        JOIN preorders p ON pod.preorder_id = p.preorder_id
        JOIN branchs b ON pod.branch_id = b.branch_id
        WHERE p.is_deleted = false
        GROUP BY
            b.branch_name,
            DATE(p.created_at),
            CASE
                WHEN p.created_at::time >= '17:00:00' OR p.created_at::time < '11:00:00'
                    THEN 'CA_1'
                WHEN p.created_at::time >= '11:00:00' AND p.created_at::time < '17:00:00'
                    THEN 'CA_2'
                ELSE 'UNKNOWN'
            END
        ORDER BY order_date DESC, b.branch_name
    """,
            nativeQuery = true
    )
    List<Object[]> getPreorderSendNative();

    List<PreOrderDetail> findAllByPreorderDetailIdIn(List<Long> ids);

    List<PreOrderDetail> findAllByPreorderId(Long preorderId);
}
