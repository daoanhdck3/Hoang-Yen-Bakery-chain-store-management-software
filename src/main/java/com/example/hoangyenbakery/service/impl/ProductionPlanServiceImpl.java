package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.repository.ProductionPlanRepository;
import com.example.hoangyenbakery.service.ProductionPlanService;
import com.example.hoangyenbakery.utils.GeneralService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ProductionPlanServiceImpl implements ProductionPlanService {

    @Autowired
    private ProductionPlanRepository productionPlanRepository;
    @Autowired
    private GeneralService generalService;

    @Override
    public ServiceResult<Page<ProductionPlan>> getAllProductionPlan(Pageable pageable) {
        return null;
    }

    @Override
    public ServiceResult<ProductionPlan> getProductionPlanByCode(String planCode) {
        return null;
    }

    @Override
    public ServiceResult<ProductionPlan> getProductionPlanByName(String name) {
        return null;
    }

    @Override
    public ServiceResult<ProductionPlan> findOrInitializeProductionPlanAuto(ProductionPlan productionPlan) {
        ProductionPlan checkExits = productionPlanRepository
                .findByPlanDateAndProductionShiftAndIsDeletedIsFalse(productionPlan.getPlanDate(),productionPlan.getProductionShift())
                .orElse(null);

        if (checkExits == null) {
            productionPlan.setPlanCode(generalService.generatePlanCode(productionPlan.getPlanDate()
                    ,ProductionShift.valueOf(productionPlan.getProductionShift())));

            return ServiceResult.success(productionPlan,"Create Production Plan");
        }else return ServiceResult.success(checkExits,"Production Plan already exists");
    }

    @Override
    public ServiceResult<ProductionPlan> updateProductionPlan(String planCode, ProductionPlan productionPlan) {
        return null;
    }

    @Override
    public ServiceResult<ProductionPlan> deleteProductionPlan(String planCode) {
        return null;
    }
}
