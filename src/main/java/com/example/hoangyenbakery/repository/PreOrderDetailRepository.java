package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrderDetail;
import com.example.hoangyenbakery.entity.dto.response.PlanDetailRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Repository
public interface PreOrderDetailRepository extends JpaRepository<PreOrderDetail, Long> {
    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.PlanDetailRes(
            c.branchId,
            p.preorderId,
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
    Page<PlanDetailRes> findPlanDetailsByStatusAndCreatedAtBetween(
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
            DATE(p.delivery_date) AS order_date,
            CASE
                WHEN p.delivery_time::time >= '17:00:00' OR p.delivery_time::time < '11:00:00'
                    THEN 'CA_1'
                WHEN p.delivery_time::time >= '11:00:00' AND p.delivery_time::time < '17:00:00'
                    THEN 'CA_2'
                ELSE 'UNKNOWN'
            END AS shift,
            p.status AS order_status,
            COUNT(*) AS total_orders,
            SUM(pod.quantity) AS total_quantity,
            SUM(pod.subtotal) AS total_amount,
            ARRAY_AGG(pod.preorder_detail_id) AS detail_ids
        FROM preorder_detail pod
        JOIN preorders p ON pod.preorder_id = p.preorder_id
        JOIN branchs b ON pod.branch_id = b.branch_id
        WHERE p.is_deleted = false and (p.status = 'PRODUCTION_SUCCESS' or p.status = 'REQUEST_SEND' or p.status = 'PENDING_READY' or p.status = 'READY' )
        GROUP BY
            b.branch_name,
            DATE(p.delivery_date),
            shift,
            p.status
        ORDER BY order_date DESC, b.branch_name
    """,
            nativeQuery = true
    )
    List<Object[]> getPreorderSendNative();

    List<PreOrderDetail> findAllByPreorderDetailIdIn(List<Long> ids);

    List<PreOrderDetail> findAllByPreorderId(Long preorderId);

    List<PreOrderDetail> findAllByPreorderIdIn(Set<Long> ids);
}
