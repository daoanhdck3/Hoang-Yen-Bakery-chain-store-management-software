package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ProductionPlan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ProductionPlanRepository extends JpaRepository<ProductionPlan, Long> {
    Optional<ProductionPlan> findByPlanDateAndProductionShiftAndIsDeletedIsFalse(LocalDate planDate, String productionShift);
}
