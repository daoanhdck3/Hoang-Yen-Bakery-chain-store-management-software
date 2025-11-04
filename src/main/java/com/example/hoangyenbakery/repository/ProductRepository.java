package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
