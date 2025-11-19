package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.request.CreateProductionPlanReq;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.request.UpdatePlanReq;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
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
    ServiceResult<ProductionPlan> getProductionPlanById(Long id);
    ServiceResult<ProductionPlan> findOrInitializeProductionPlanAuto(ProductionPlan productionPlan);
    ServiceResult<ProductionPlan> updateProductionPlan(Long planId, UpdatePlanReq productionPlan);
    ServiceResult<ProductionPlan> deleteProductionPlan(String planCode);

    ServiceResult<ProductionPlan> createProductionPlan(CreateProductionPlanReq productionPlan);
    ServiceResult<ProductionPlan> createApplicationToManager(Long planId);
    ServiceResult<PdfFileDto> printPlan(Long planId);
    ServiceResult<Applications> productionSuccess(ProcessPlanSuccessReq processPlanSuccessReq);
}
