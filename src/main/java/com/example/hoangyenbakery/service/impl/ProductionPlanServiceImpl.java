package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ApprovalRequest;
import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.request.CreateProductionPlanReq;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.request.UpdatePlanReq;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.entity.enums.PlanStatus;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.InternalServerError;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.ProductionPlanRepository;
import com.example.hoangyenbakery.service.ProductionPlanDetailService;
import com.example.hoangyenbakery.service.ProductionPlanService;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.PdfService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class ProductionPlanServiceImpl implements ProductionPlanService {

    private final ProductionPlanRepository productionPlanRepository;
    private final GeneralService generalService;
    private final PdfService pdfService;
    private final GeneralMatrixService generalMatrixService;
    private final ApproveMatrixService approveMatrixService;
    private final ProductionPlanDetailService productionPlanDetailService;

    @Override
    public ServiceResult<Page<ProductionPlan>> getAllProductionPlan(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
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
    public ServiceResult<ProductionPlan> updateProductionPlan(Long planId, UpdatePlanReq productionPlan) {
        ProductionPlan planUpdate = getProductionPlanById(planId).getData();

        if (!PlanStatus.CREATE.toString().equals(planUpdate.getStatus())) throw new BadRequestException("Cannot Update Production Plan");

        planUpdate.setPlanName(productionPlan.getPlanName());
        planUpdate.setPlanDate(productionPlan.getPlanDate());
        planUpdate.setProductionShift(productionPlan.getProductionShift());
        planUpdate.setNote(productionPlan.getNote());

        productionPlanRepository.save(planUpdate);

        return ServiceResult.success(planUpdate,"Update Production Plan");
    }

    @Override
    public ServiceResult<ProductionPlan> deleteProductionPlan(String planCode) {
        return null;
    }

    @Override
    public ServiceResult<ProductionPlan> createProductionPlan(CreateProductionPlanReq productionPlanReq) {
        String planCode = generalService.generatePlanCode(productionPlanReq.getPlanDate(),
                ProductionShift.valueOf(productionPlanReq.getProductionShift()));

        if (productionPlanReq.getPlanDate().isBefore(LocalDate.now())) throw new BadRequestException("Plan date need after today");
        ProductionPlan planCodeCheck = productionPlanRepository.findByIsDeletedIsFalseAndPlanCode(planCode).orElse(null);
        if (planCodeCheck != null) throw new ResourceExistException("Production Plan already exists");

        ProductionPlan plan = ProductionPlan.builder()
                .planCode(planCode)
                .planDate(productionPlanReq.getPlanDate())
                .createdAt(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getId())
                .productionShift(productionPlanReq.getProductionShift())
                .note(productionPlanReq.getNote())
                .description(productionPlanReq.getNote())
                .isDeleted(false)
                .status(PlanStatus.CREATE.toString())
                .planName(productionPlanReq.getPlanName())
                .build();

        productionPlanRepository.save(plan);

        return ServiceResult.success(plan,"Create Production Plan");
    }

    @Transactional
    @Override
    public ServiceResult<ProductionPlan> createApplicationToManager(Long planId) {
        ProductionPlan plan = getProductionPlanById(planId).getData();
        plan.setStatus(PlanStatus.PENDING.toString());

        productionPlanRepository.save(plan);

        Applications application = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Kế hoạch sản xuất "+ plan.getPlanDate().toString())
                .description(plan.getDescription())
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.PRODUCTION_STAFF_TO_MANAGER.name())
                .exportWarehouse("HQ")
                .importWarehouse("HQ")
                .exportReason("Xuất để sản xuất")
                .entityId(planId)
                .entityName("com.example.hoangyenbakery.repository.ProductionPlanRepository")
                .entityCode(plan.getPlanCode())
                .planId(planId)
                .beanName(ApprovalBeanName.PRODUCTION_PLAN_HANDLER.toString())
                .build();

        approveMatrixService.createRequest(application, ModuleCode.PRODUCTION_STAFF_TO_MANAGER, ApprovalBeanName.PRODUCTION_PLAN_HANDLER);
        return ServiceResult.success(plan,"Create Application To Manager");
    }

    @Override
    public ServiceResult<PdfFileDto> printPlan(Long planId) {
        ProductionPlan plan = getProductionPlanById(planId).getData();
        Applications applications = generalService.getApplicationsByPlanId(planId);

        ApprovalRequest approvalRequest = generalMatrixService.getApprovalRequest(applications.getId());
        ApprovalRequestDetail approvalRequestDetail = generalMatrixService.getApprovalRequestDetail(applications.getId());

        String requester = generalService.getUserFromId(approvalRequest.getRequesterId()).getDisplayName();
        String approve = generalService.getUserFromId(approvalRequestDetail.getApproverId()).getDisplayName();
        if (approvalRequestDetail == null) throw new InternalServerError("Application Not Approved");
        String fileName = "ke-hoach-san-xuat-"+plan.getPlanDate() + "-" + plan.getProductionShift() + ".pdf";
        byte[] data = pdfService.generateProductionPlanPdf(applications,requester,approve);

        PdfFileDto result = new PdfFileDto(data,fileName);
        return ServiceResult.success(result,"Generate Phieu Xuat Pdf Successfully");
    }

    @Transactional
    @Override
    public ServiceResult<Applications> productionSuccess(ProcessPlanSuccessReq processPlanSuccessReq) {
        ProductionPlan plan = getProductionPlanById(processPlanSuccessReq.getPlanId()).getData();

        if (!PlanStatus.APPROVE.toString().equals(plan.getStatus())) throw new BadRequestException("kế hoạch chưa sản xuất");

        plan.setStatus(PlanStatus.WAIT_TO_COMPLETE.toString());
        productionPlanRepository.save(plan);

        //cập nhật số lượng sản xuất thực tế
        productionPlanDetailService.proccessSuccess(processPlanSuccessReq);

        Applications application = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Biên bản hoàn thành sản xuất"+ plan.getPlanCode())
                .description(plan.getDescription())
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.PRODUCTION_STAFF_TO_MANAGER.name())
                .exportWarehouse("HQ")
                .importWarehouse("HQ")
                .entityId(processPlanSuccessReq.getPlanId())
                .entityName("com.example.hoangyenbakery.repository.ProductionPlanRepository")
                .entityCode(plan.getPlanCode())
                .planId(processPlanSuccessReq.getPlanId())
                .beanName(ApprovalBeanName.PRODUCTION_SUCCESS.toString())
                .build();

        approveMatrixService.createRequest(application, ModuleCode.PRODUCTION_STAFF_TO_MANAGER, ApprovalBeanName.PRODUCTION_SUCCESS);
        return ServiceResult.success(application,"Gửi thành công yêu cầu xác nhận sản phẩm sản xuất");
    }
}
