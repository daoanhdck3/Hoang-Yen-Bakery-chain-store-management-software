package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public interface ProductionPlanService {
    ServiceResult<Page<ProductionPlan>> getAllProductionPlan(int page, int size);
    ServiceResult<ProductionPlan> getProductionPlanByCode(String planCode);
    ServiceResult<ProductionPlan> getProductionPlanByName(String name);

    ServiceResult<ProductionPlan> findOrInitializeProductionPlanAuto(ProductionPlan productionPlan);
    ServiceResult<ProductionPlan> updateProductionPlan(String planCode, ProductionPlan productionPlan);
    ServiceResult<ProductionPlan> deleteProductionPlan(String planCode);

    ServiceResult<ProductionPlan> createProductionPlan(ProductionPlan productionPlan);

}
