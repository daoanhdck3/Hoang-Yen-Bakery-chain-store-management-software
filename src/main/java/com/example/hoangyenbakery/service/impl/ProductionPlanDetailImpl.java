package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.PreOrderDetailStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.service.ProductionPlanDetailService;
import com.example.hoangyenbakery.service.RecipeService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductionPlanDetailImpl implements ProductionPlanDetailService {

    @Autowired
    private ProductionPlanDetailRepository productionPlanDetailRepository;
    @Autowired
    private ProductionPlanRepository productionPlanRepository;
    @Autowired
    private GeneralService generalService;
    @Autowired
    private RecipeDetailRepository recipeDetailRepository;
    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private MaterialForProductionRepository materialForProductionRepository;
    private final RecipeService recipeService;
    private final ProductCodeService productCodeService;
    private final MaterialCodeRepository materialCodeRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;

    @Transactional
    @Override
    public ServiceResult<List<ProductionPlanDetail>> createListProductionPlanDetail(Long productionPlanId, List<PlanDetailReq> planDetailReqs) {
        ProductionPlan plan = productionPlanRepository.findByPlanId(productionPlanId).orElseThrow(() -> new NotFound("productionPlanId"));

        List<ProductionPlanDetail> listSave = new ArrayList<>();

        //nguyên liệu tiêu hao cộng tổng theo loại nguyên lệu
        Map<String, BigDecimal> materialConsumption = new HashMap<>();
        // Lấy toàn bộ recipeId cần dùng
        Set<Long> recipeIds = planDetailReqs.stream()
                .map(req -> recipeService.findByProductCode(req.getProductCode()).getData().getRecipeId())
                .collect(Collectors.toSet());

        // Query toàn bộ RecipeDetail trong 1 lần
        List<RecipeDetail> allRecipeDetails = recipeDetailRepository.findByRecipeIdIn(recipeIds);

        // Gom recipeDetail theo recipeId để truy cập nhanh
        Map<Long, List<RecipeDetail>> recipeDetailMap = allRecipeDetails.stream()
                .collect(Collectors.groupingBy(RecipeDetail::getRecipeId));

        //cập nhật status của preorder details
        Set<Long> preOrderIds = planDetailReqs.stream()
                .map(PlanDetailReq::getPreorderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<PreOrderDetail> preOrderDetailList = preOrderIds.isEmpty()
                ? Collections.emptyList()
                : preOrderDetailRepository.findAllByPreorderIdIn(preOrderIds);

        for(PreOrderDetail preOrderDetail : preOrderDetailList){
            preOrderDetail.setStatus(PreOrderDetailStatus.PRODUCTION.toString());
        }
        preOrderDetailRepository.saveAll(preOrderDetailList);

        for (PlanDetailReq planDetailReq : planDetailReqs) {
            ServiceResult<ProductCode> productCode = productCodeService.findByProductCode(planDetailReq.getProductCode());
            ServiceResult<Recipe> recipeServiceResult = recipeService.findByProductCode(planDetailReq.getProductCode());
            Recipe recipe = recipeServiceResult.getData();


            //số_làm_tròn = ((số_yêu_cầu + min - 1) / min) * min
            int numberOfCakeProduction = ((planDetailReq.getQuantity() + recipe.getBatchSize() - 1) / recipe.getBatchSize()) * recipe.getBatchSize();
            //gấp số lần batchSize -> tính nguyên liệu tiêu hao
            int gap = numberOfCakeProduction / recipe.getBatchSize();

            ProductionPlanDetail productionPlanDetail = ProductionPlanDetail.builder()
                    .quantity(numberOfCakeProduction)
                    .requestedQuantity(planDetailReq.getQuantity())
                    .roundedQuantity(numberOfCakeProduction)
                    .note(planDetailReq.getNote())
                    .recipeId(recipe.getRecipeId())
                    .createdBy(generalService.getCurrentUser().getUsername())
                    .createdAt(LocalDateTime.now())
                    .isDeleted(false)
                    .productCode(productCode.getData().getProductCode())
                    .productName(productCode.getData().getProductName())
                    .planId(plan.getPlanId())
                    .branchId(planDetailReq.getFromBranchId())
                    .preorderId(planDetailReq.getPreorderId())
                    .build();

            listSave.add(productionPlanDetail);

            List<RecipeDetail> recipeDetails = recipeDetailMap.get(recipe.getRecipeId());
            if (recipeDetails == null) continue;

            //cộng tổng nguyên liệu tiêu hao theo từng materialCode
            for (RecipeDetail rd : recipeDetails) {
                BigDecimal totalMaterial = rd.getQuantityRequired().multiply(BigDecimal.valueOf(gap));
                materialConsumption.merge(rd.getMaterialCode(), totalMaterial, BigDecimal::add);
            }
        }

        // Lấy danh sách material theo code 1 lần duy nhất để tránh query trong vòng lặp
        Set<String> materialCodes = materialConsumption.keySet();
        List<MaterialCode> materials = materialCodeRepository.findByMaterialCodeIn(materialCodes);

        // Gom theo materialCode để truy xuất nhanh
        Map<String, MaterialCode> materialMap = materials.stream()
                .collect(Collectors.toMap(MaterialCode::getMaterialCode, m -> m));
        // (Optional) Lưu bảng nguyên liệu tiêu hao
        List<MaterialForProduction> materialRequests = materialConsumption.entrySet().stream()
                .map(entry -> {
                    MaterialCode material = materialMap.get(entry.getKey());
                    return MaterialForProduction.builder()
                            .planId(productionPlanId)
                            .materialCode(entry.getKey())
                            .materialName(material.getMaterialName())
                            .unit(material.getUom())
                            .unitPrice(material.getPrice())
                            .totalPrice(material.getPrice().multiply(entry.getValue()))
                            .requestedQuantity(entry.getValue())
                            .consumableMaterial(entry.getValue())
                            .build();
                }).collect(Collectors.toList());

        materialForProductionRepository.saveAll(materialRequests);
        productionPlanDetailRepository.saveAll(listSave);

        return ServiceResult.success(listSave, "productionPlanDetail created");
    }
    @Override
    public ServiceResult<Page<ProductionPlanDetail>> viewDetailProductionPlan(Long planId, int page, int size) {
        Page<ProductionPlanDetail> planDetails = productionPlanDetailRepository.findByPlanIdAndIsDeletedIsFalse(planId, PageRequest.of(page, size));
        return ServiceResult.success(planDetails,"productionPlanDetail viewed");
    }

    @Transactional
    @Override
    public ServiceResult<List<ProductionPlanDetail>> proccessSuccess(ProcessPlanSuccessReq processPlanSuccessReq) {
        List<ProductionPlanDetail> planDetails = productionPlanDetailRepository.findByPlanId(processPlanSuccessReq.getPlanId());

        Map<Long, Integer> realQuantity = processPlanSuccessReq.getRealQuantity().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> Long.valueOf(e.getKey()),
                        Map.Entry::getValue
                ));

        List<ProductionPlanDetail> listSave = new ArrayList<>();
        for (ProductionPlanDetail planDetail : planDetails) {
            planDetail.setRealQuantity(realQuantity.get(planDetail.getPlanDetailId()));
            planDetail.setUpdatedAt(LocalDateTime.now());
            planDetail.setUpdatedBy(generalService.getCurrentUser().getUsername());

            listSave.add(planDetail);
        }

        productionPlanDetailRepository.saveAll(listSave);
        return ServiceResult.success(listSave, "productionPlanDetail viewed");
    }
}
