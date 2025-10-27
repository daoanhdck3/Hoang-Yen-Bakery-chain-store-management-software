package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductId(Long id);

    Page<Product> findByBranchIdAndIsDeletedFalse(Long branchId, Pageable pageable);
}
