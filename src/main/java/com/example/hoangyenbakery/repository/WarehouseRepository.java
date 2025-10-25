package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    List<Warehouse> findByWarehouseId(Long warehouseId);

    Warehouse findByBranchId(Long branchId);
}
