package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    Boolean existsByProductIdAndBranchIdAndIsDeletedFalse(Long productId, Long branchId);
    
    List<Warehouse> findByWarehouseId(Long warehouseId);

    Optional<Warehouse> findByBranchIdAndProductIdAndIsDeletedFalse(Long branchId, Long productId);

    Warehouse findByBranchId(Long branchId);
}
