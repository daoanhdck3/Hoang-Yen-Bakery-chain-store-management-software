package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    Page<ProductCategory> findAllByIsDeletedFalse(Pageable pageable);
    Optional<ProductCategory> findByCategoryIdAndIsDeletedFalse(Long id);
    Optional<ProductCategory> findProductCategoryByCategoryIdAndIsDeletedFalse(Long id);
    Optional<ProductCategory> findByCategoryName(String categoryName);


    @Query("""
    SELECT DISTINCT c
    FROM ProductCategory c
    JOIN Product p ON p.categoryId = c.categoryId
    JOIN Warehouse w ON w.productId = p.productId
    WHERE w.branchId = :branchId
      AND w.isDeleted = false
      AND p.isDeleted = false
      AND c.isDeleted = false
""")
    Page<ProductCategory> findAllByBranch(@Param("branchId") Long branchId, Pageable pageable);
}
