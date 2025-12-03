package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Warehouse;
import com.example.hoangyenbakery.entity.dto.response.order.LowStockProductResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    Boolean existsByProductIdAndBranchIdAndIsDeletedFalse(Long productId, Long branchId);
    
    List<Warehouse> findByWarehouseId(Long warehouseId);

    Optional<Warehouse> findByBranchIdAndProductIdAndIsDeletedFalse(Long branchId, Long productId);

    Warehouse findByBranchId(Long branchId);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.order.LowStockProductResponse(
        p.productId,
        p.productName,
        p.productCode,
        w.quantity,
        w.minStockLevel,
        w.branchId
    )
    FROM Warehouse w
    JOIN Product p ON p.productId = w.productId
    WHERE w.branchId = :branchId
      AND w.isDeleted = false
      AND p.isDeleted = false
      AND w.quantity <= w.minStockLevel
""")
    List<LowStockProductResponse> findLowStockProducts(@Param("branchId") Long branchId);
}
