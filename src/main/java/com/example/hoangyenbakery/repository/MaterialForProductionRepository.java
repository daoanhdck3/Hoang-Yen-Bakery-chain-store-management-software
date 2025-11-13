package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.MaterialForProduction;
import com.example.hoangyenbakery.entity.dto.response.MaterialForProductionDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialForProductionRepository extends JpaRepository<MaterialForProduction, Long> {
    List<MaterialForProduction> findByApplicationId(Long applicationId);

    @Query("""
        SELECT new com.example.hoangyenbakery.entity.dto.response.MaterialForProductionDto(
            c.materialCode,
            c.materialName,
            c.unit,
            SUM(c.requestedQuantity)
        )
        FROM MaterialForProduction c
        WHERE c.planId = :planId
        GROUP BY c.materialCode, c.materialName, c.unit
    """)
    List<MaterialForProductionDto> findListMaterialForProduction(@Param("planId") Long planId);

}
