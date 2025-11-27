package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromPlan;
import com.example.hoangyenbakery.entity.dto.request.RequestSendProduct;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.WareHouseHQService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class WareHouseHQServiceImpl implements WareHouseHQService {

    private final ProductRepository productRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionPlanDetailRepository productionPlanDetailRepository;
    private final ApproveMatrixService approveMatrixService;
    private final GeneralService generalService;
    private final ProductionBatchRepository productionBatchRepository;
    private final ProductCodeRepository productCodeRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;
    private final PreOrderRepository preOrderRepository;
    private final ProductSendRepository productSendRepository;

    /**
     * tạo các bản ghi product từ production plan detail
     * */
    @Override
    public ServiceResult<Applications> getProductFromProduction(ImportProductFromPlan importProductFromPlan) {
        ProductionPlan plan = productionPlanRepository.findById(importProductFromPlan.getPlanId())
                .orElseThrow(() -> new RuntimeException("productionPlan not found"));
        List<ProductionPlanDetail> planDetailList = productionPlanDetailRepository.findByPlanId(importProductFromPlan.getPlanId());
        List<String> productCodeIn = planDetailList.stream()
                .map(ProductionPlanDetail::getProductCode)
                .collect(Collectors.toList());
        List<ProductCode> productCodes = productCodeRepository.findByIsDeletedIsFalseAndProductCodeIn(productCodeIn);

        Map<String,ProductCode> productCodeMap = productCodes.stream()
                .collect(Collectors.toMap(ProductCode::getProductCode, Function.identity()));

        ProductionBatch productionBatch = ProductionBatch.builder()
                .planId(importProductFromPlan.getPlanId())
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .isDeleted(false)
                .build();
        productionBatchRepository.save(productionBatch);

        List<Product> listSave = new ArrayList<>();
        for (ProductionPlanDetail planDetail : planDetailList) {
            ProductCode productCode = productCodeMap.get(planDetail.getProductCode());
            Product product = Product.builder()
                    .productCode(planDetail.getProductCode())
                    .productName(planDetail.getProductName())
                    .price(productCode.getPrice())
                    .imageSource(productCode.getImageSource())
                    .isCurrent(true)
                    .createdBy(generalService.getCurrentUser().getUsername())
                    .createdDate(LocalDateTime.now())
                    .isDeleted(false)
                    .categoryId(productCode.getCategoryId())
                    .productionBatch(productionBatch.getBatchId())
                    .status(ProductStatus.PENDING.toString())
                    .branchId(1L)
                    .quantity(importProductFromPlan.getRealQuantityImport().get(planDetail.getPlanDetailId()))
                    .build();

            listSave.add(productRepository.save(product));
        }

        productRepository.saveAll(listSave);

        Applications applications = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Xác nhận nhập thành phẩm từ sản xuất")
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.WAREHOUSE_STAFF_TO_MANAGER.name())
                .entityId(productionBatch.getBatchId())
                .entityName("com.example.hoangyenbakery.repository.ProductionBatchRepository")
                .entityCode(plan.getPlanCode())
                .beanName(ApprovalBeanName.IMPORT_PRODUCT_FROM_PLAN.toString())
                .build();

        approveMatrixService.createRequest(applications, ModuleCode.WAREHOUSE_STAFF_TO_MANAGER, ApprovalBeanName.IMPORT_PRODUCT_FROM_PLAN);
        return ServiceResult.success(applications,"import production from production plan");
    }

    @Override
    public ServiceResult<Applications> requestSendProduct(Long branchId, RequestSendProduct requestSendProduct) {
        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findByIsDeletedIsFalseAndBranchIdAndStatus(branchId, PreOrderStatus.PRODUCTION_SUCCESS.toString());

        List<Product> listProductInHQ = productRepository.findByIsDeletedIsFalseAndBranchIdAndStatus(1L, ProductStatus.APPROVED.toString());
        Map<String, Product> productMap = listProductInHQ.stream()
                .collect(Collectors.toMap(
                        Product::getProductCode,
                        product -> product
                ));

        ProductSend productSend = ProductSend.builder()
                .sendCode(generalService.generateProductSendCode())
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .isDeleted(false)
                .status(ProductStatus.PENDING.toString())
                .build();
        productSendRepository.save(productSend);
        List<Product> listSave = new ArrayList<>();
        for (PreOrderDetail preOrderDetail : preOrderDetailList) {
            Product productInHQ = productMap.get(preOrderDetail.getProductCode());
            Product productSendToBranch = Product.builder()
                    .productCode(productInHQ.getProductCode())
                    .productName(productInHQ.getProductName())
                    .price(productInHQ.getPrice())
                    .imageSource(productInHQ.getImageSource())
                    .isCurrent(true)
                    .createdBy(generalService.getCurrentUser().getUsername())
                    .createdDate(LocalDateTime.now())
                    .isDeleted(false)
                    .categoryId(productInHQ.getCategoryId())
                    .productionBatch(productInHQ.getProductionBatch())
                    .productSend(productSend.getSendId())
                    .status(ProductStatus.PENDING.toString())
                    .branchId(branchId)
                    .quantity(requestSendProduct.getRealQuantitySend().get(preOrderDetail.getPreorderDetailId()))
                    .build();

            listSave.add(productRepository.save(productSendToBranch));
        }
        productRepository.saveAll(listSave);

        Applications applications = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Yêu cầu xuất thành phẩm đến chi nhánh: "+generalService.getBranchName(branchId))
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.WAREHOUSE_STAFF_TO_MANAGER.name())
                .entityId(productSend.getSendId())
                .entityCode(productSend.getSendCode())
                .entityName("com.example.hoangyenbakery.repository.ProductSendRepository")
                .beanName(ApprovalBeanName.REQUEST_EXPORT_PRODUCT.toString())
                .build();

        approveMatrixService.createRequest(applications,
                ModuleCode.WAREHOUSE_STAFF_TO_MANAGER,
                ApprovalBeanName.REQUEST_EXPORT_PRODUCT);
        return ServiceResult.success(applications,"request ex product");
    }

    @Override
    public ServiceResult<List<Product>> getProductSend(Long sendId) {
        List<Product> result = productRepository.findAllByProductSend(sendId);
        return ServiceResult.success(result,"get product send");
    }
}
