package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.request.CreateProductionPlanReq;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.exception.InternalServerError;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.ProductionPlanRepository;
import com.example.hoangyenbakery.service.ProductionPlanService;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.PdfService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class ProductionPlanServiceImpl implements ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;
    private final GeneralService generalService;
    private final PdfService pdfService;
    private final ApproveMatrixService approveMatrixService;

    @Override
    public ServiceResult<Page<ProductionPlan>> getAllProductionPlan(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductionPlan> productionPlans = productionPlanRepository.findByIsDeletedIsFalse(pageable);
        return ServiceResult.success(productionPlans,"Get All Production Plan Successfully");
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
    public ServiceResult<ProductionPlan> getProductionPlanById(Long id) {
        ProductionPlan plan = productionPlanRepository.findByPlanId(id).orElseThrow(() -> new NotFound("Not found"));
        return ServiceResult.success(plan,"Get Production Plan Successfully");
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

    @Override
    public ServiceResult<ProductionPlan> createProductionPlan(CreateProductionPlanReq productionPlanReq) {
        String planCode = generalService.generatePlanCode(productionPlanReq.getPlanDate(),
                ProductionShift.valueOf(productionPlanReq.getProductionShift()));

        ProductionPlan plan = ProductionPlan.builder()
                .planCode(planCode)
                .planDate(productionPlanReq.getPlanDate())
                .createdAt(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getId())
                .productionShift(productionPlanReq.getProductionShift())
                .build();

        productionPlanRepository.save(plan);

        return ServiceResult.success(plan,"Create Production Plan");
    }

    @Override
    public ServiceResult<ProductionPlan> createApplicationToManager(Long planId) {
        
        return null;
    }

    @Override
    public ServiceResult<PdfFileDto> printPlan(Long planId) {
        ProductionPlan plan = getProductionPlanById(planId).getData();
        Applications applications = generalService.getApplicationsByPlanId(planId);

        if (!approveMatrixService.checkApplicationApprove(applications.getId())) throw new InternalServerError("Application Not Approved");

        String fileName = "ke-hoach-san-xuat-"+plan.getPlanDate() + "-" + plan.getProductionShift() + ".pdf";
        byte[] data = pdfService.generateProductionPlanPdf(applications);

        PdfFileDto result = new PdfFileDto(data,fileName);
        return ServiceResult.success(result,"Generate Phieu Xuat Pdf Successfully");
    }
}
