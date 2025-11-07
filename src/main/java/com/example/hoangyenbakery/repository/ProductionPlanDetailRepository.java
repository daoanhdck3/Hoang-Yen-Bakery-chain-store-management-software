package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductionPlanDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionPlanDetailRepository extends JpaRepository<ProductionPlanDetail, Long> {


    List<ProductionPlanDetail> findByPlanId(Long planId);
}
