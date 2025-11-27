package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.response.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductId(Long id);

    Optional<Product> findByProductIdAndIsDeletedFalse(Long id);

    Optional<Product> findByProductCode(String productCode);

    Page<Product> findByBranchIdAndIsDeletedFalse(Long branchId, Pageable pageable);

    List<Product> findByProductIdIn(Collection<Long> productIds);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.product.ProductResponse(
        p.productId,
        p.productCode,
        p.productName,
        p.productType,
        p.uomDefault,
        p.price,
        p.brand,
        p.imageSource,
        p.specification,
        p.startDate,
        p.endDate,
        p.isCurrent,
        p.categoryId,
        w.quantity
    )
    FROM Product p
    JOIN Warehouse w ON p.productId = w.productId
    WHERE w.branchId = :branchId
      AND w.isDeleted = false
      AND w.quantity > 0
      AND p.isDeleted = false
      AND p.status = 'APPROVED'
""")
    Page<ProductResponse> findProductsInWarehouseByBranch(@Param("branchId") Long branchId, Pageable pageable);
    Page<Product> findByIsDeletedFalse(Pageable pageable);

    List<Product> findByIsDeletedIsFalseAndBranchIdAndStatusAndProductionBatch(Long branchId, String status, Long productionBatch);
    List<Product> findByIsDeletedIsFalseAndBranchIdAndStatus(Long branchId, String status);

    List<Product> findAllByProductSend(Long productSend);

    List<Product> getProductByProductSend(Long productSend);
}
