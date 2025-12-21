package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.response.CountProductInBranchHQRes;
import com.example.hoangyenbakery.entity.dto.response.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductId(Long id);

    boolean existsByProductCodeAndBranchId(String productCode, Long branchId);

    Optional<Product> findByProductIdAndIsDeletedFalse(Long id);

    Optional<Product> findByProductCode(String productCode);

    Page<Product> findByBranchIdAndIsDeletedFalse(Long branchId, Pageable pageable);

    List<Product> findByBranchIdAndProductCodeAndIsDeletedFalseOrderByCreatedDateAsc(
            Long branchId, String productCode);

    List<Product> findAllByIsDeletedIsFalseAndProductCodeAndBranchIdAndStatusAndEndDateAfterAndQuantityGreaterThanOrderByCreatedDateAsc(
            String productCode,
            Long branchId,
            String status,
            LocalDate now,
            Integer quantity
    );


    Boolean existsByProductCodeAndBranchIdAndIsDeletedFalse(String productCode, Long branchId);

    List<Product> findByProductIdIn(Collection<Long> productIds);

    @Query("""
    SELECT COALESCE(SUM(p.quantity), 0)
    FROM Product p
    WHERE p.productCode = :productCode
      AND p.branchId = :branchId
      AND p.isDeleted = false
""")
    Long getTotalQuantityByProductCodeAndBranch(
            @Param("productCode") String productCode,
            @Param("branchId") Long branchId
    );

    @Query("""
  SELECT new com.example.hoangyenbakery.entity.dto.response.product.ProductResponse(
      MIN(p.productId),
      p.productCode,
      p.productName,
      p.price,
      p.brand,
      p.imageSource,
      p.categoryId,
      SUM(p.quantity)
  )
  FROM Product p
  WHERE p.branchId = :branchId
    AND p.isDeleted = false
    AND p.status = 'APPROVED'
    AND (:productCode IS NULL OR p.productCode LIKE %:productCode%)
    AND (:productName IS NULL OR p.productName LIKE %:productName%)
    AND (:categoryId IS NULL OR p.categoryId = :categoryId)
    AND (p.endDate > current_date())
  GROUP BY 
      p.productCode,
      p.productName,
      p.price,
      p.brand,
      p.imageSource,
      p.categoryId
""")
    Page<ProductResponse> findProductsInWarehouseByBranch(
            @Param("branchId") Long branchId,
            @Param("productCode") String productCode,
            @Param("productName") String productName,
            @Param("categoryId") Long categoryId,
            Pageable pageable);

    Page<Product> findByIsDeletedFalse(Pageable pageable);

    List<Product> findByIsDeletedIsFalseAndBranchIdAndStatusAndProductionBatch(Long branchId, String status, Long productionBatch);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.CountProductInBranchHQRes(
                p.productCode,
                p.productName,
                p.price,
                p.imageSource,
                p.categoryId,
                p.productionBatch,
                p.productSend,
                SUM(p.quantity)
        )
              from Product p 
                  where p.branchId = :branchId and p.status = 'APPROVED'
                      group by p.productCode,
                p.productName,
                p.price,
                p.imageSource,
                p.categoryId,
                p.productionBatch,
                p.productSend
    """)
    List<CountProductInBranchHQRes> findByIsDeletedIsFalseAndBranchIdAndStatus(@Param("branchId") Long branchId);

    List<Product> findAllByProductSend(Long productSend);

    List<Product> getProductByProductSend(Long productSend);

    List<Product> findAllByIsDeletedIsFalseAndBranchIdAndStatusAndEndDateAfterAndProductCodeInOrderByCreatedDateAsc(
            Long branchId,
            String status,
            LocalDate endDate,
            Collection<String> productCodes
    );

    List<Product> findAllByIsDeletedIsFalseAndBranchIdAndStatusAndProductCodeInAndQuantityGreaterThanOrderByCreatedDate(
            Long branchId,
            String status,
            Collection<String> productCodes,
            Integer quantity
    );

    List<Product> findAllByIsDeletedIsFalseAndStatusAndBranchIdAndProductCodeAndQuantityGreaterThanOrderByProductIdAsc(
            String status,
            Long branchId,
            String productCode,
            Integer quantity
    );

}
