package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    Page<ProductCategory> findAllByIsDeletedFalse(Pageable pageable);
    Optional<ProductCategory> findByCategoryIdAndIsDeletedFalse(Long id);
    Optional<ProductCategory> findProductCategoryByCategoryIdAndIsDeletedFalse(Long id);
    Optional<ProductCategory> findByCategoryName(String categoryName);
}
