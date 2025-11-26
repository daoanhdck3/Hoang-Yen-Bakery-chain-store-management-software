package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrderDetail;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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
        WHERE c.isDeleted = false
          AND c.status = :status
          AND c.createdAt BETWEEN :createdAtAfter AND :createdAtBefore
    """)
    Page<PlanDetailReq> findPlanDetailsByStatusAndCreatedAtBetween(
            @Param("status") String status,
            @Param("createdAtAfter") LocalDateTime createdAtAfter,
            @Param("createdAtBefore") LocalDateTime createdAtBefore,
            Pageable pageable
    );

    List<PreOrderDetail> findByIsDeletedIsFalseAndBranchIdAndStatus(Long branchId, String status);
}
