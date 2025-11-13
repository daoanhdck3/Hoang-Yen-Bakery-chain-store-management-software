package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsBySupplierName(String supplierName);

    @Query("SELECT s FROM Supplier s WHERE s.isDeleted = false")
    Page<Supplier> findAllActive(Pageable pageable);

    @Query("SELECT s FROM Supplier s WHERE s.supplierId = :id AND s.isDeleted = false")
    Optional<Supplier> findActiveById(@Param("id") Long id);
}
