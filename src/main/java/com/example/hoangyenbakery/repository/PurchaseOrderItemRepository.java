package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PurchaseOrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findAllByPoId(Long poId);

    @Query("""
        SELECT i FROM PurchaseOrderItem i
        WHERE i.isDeleted = false
          AND (:poId IS NULL OR i.poId = :poId)
          AND (:materialCode IS NULL OR LOWER(i.materialCode) LIKE LOWER(CONCAT('%', :materialCode, '%')))
          AND (:startDate IS NULL OR i.createdDate >= :startDate)
          AND (:endDate IS NULL OR i.createdDate <= :endDate)
    """)
    Page<PurchaseOrderItem> searchItems(
            @Param("poId") Long poId,
            @Param("materialCode") String materialCode,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    Page<PurchaseOrderItem> findAllByIsDeletedIsFalse(Pageable pageable);

    Page<PurchaseOrderItem> findAllByIsDeletedIsFalseAndPoId(Long poId,Pageable pageable);

    List<PurchaseOrderItem> findAllByIsDeletedIsFalseAndPoId(Long poId);

}
