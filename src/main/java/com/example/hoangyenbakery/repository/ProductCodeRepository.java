package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductCodeRepository extends JpaRepository<ProductCode, Long> {
    Page<ProductCode> findByIsDeletedIsFalse (Pageable pageable);
    Optional<ProductCode> findByIsDeletedIsFalseAndProductCode(String productCode);
    Optional<ProductCode> findByIsDeletedIsFalseAndProductNameIgnoreCase(String productName);
    Optional<ProductCode> findByIsDeletedIsFalseAndProductCodeId (Long productCodeId);
}
