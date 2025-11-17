package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @Query("""
        SELECT p FROM PurchaseOrder p
        WHERE p.isDeleted = false
          AND (:poNumber IS NULL OR LOWER(p.poNumber) LIKE LOWER(CONCAT('%', :poNumber, '%')))
          AND (:minTotal IS NULL OR p.totalAmount >= :minTotal)
          AND (:maxTotal IS NULL OR p.totalAmount <= :maxTotal)
          AND (:startDate IS NULL OR p.orderDate >= :startDate)
          AND (:endDate IS NULL OR p.orderDate <= :endDate)
        ORDER BY p.createdDate DESC
    """)
    Page<PurchaseOrder> searchPurchaseOrders(
            @Param("poNumber") String poNumber,
            @Param("minTotal") BigDecimal minTotal,
            @Param("maxTotal") BigDecimal maxTotal,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );


    Page<PurchaseOrder> findAllByIsDeletedIsFalse(Pageable pageable);

    Optional<PurchaseOrder> findByPoId(Long poId);

    Optional<PurchaseOrder> findByPoNumber(String poNumber);
}
