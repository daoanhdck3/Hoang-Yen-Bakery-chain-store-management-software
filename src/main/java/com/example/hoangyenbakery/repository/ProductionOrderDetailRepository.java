package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductionOrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductionOrderDetailRepository extends JpaRepository<ProductionOrderDetail, Long> {
}
