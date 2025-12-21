package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromPlan;
import com.example.hoangyenbakery.entity.dto.request.RequestSendProduct;
import com.example.hoangyenbakery.entity.dto.response.CountProductInBranchHQRes;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.*;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.WareHouseHQService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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
        plan.setStatus(PlanStatus.WAIT_TO_IMPORT.toString());
        productionPlanRepository.save(plan);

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
                    .startDate(LocalDate.now())
                    .endDate(LocalDate.now().plusDays(Long.valueOf(productCode.getNumberDate())))
                    .branchId(1L)
                    .quantity(importProductFromPlan.getRealQuantityImport().get(planDetail.getPlanDetailId()))
                    .build();
            planDetail.setQuantity(importProductFromPlan.getRealQuantityImport().get(planDetail.getPlanDetailId()));
            planDetail.setRealQuantity(importProductFromPlan.getRealQuantityImport().get(planDetail.getPlanDetailId()));
            productionPlanDetailRepository.save(planDetail);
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

    @Transactional
    @Override
    public ServiceResult<Applications> requestSendProduct(Long branchId, RequestSendProduct requestSendProduct) {
        List<Long> preDetailIds = requestSendProduct.getRealQuantitySend().keySet().stream().toList();
        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllByPreorderDetailIdIn(preDetailIds);

        List<String> productCodes = preOrderDetailList.stream()
                .map(PreOrderDetail::getProductCode)
                .collect(Collectors.toList());

        List<ProductCode> productCodesEntity = productCodeRepository.findByIsDeletedIsFalseAndProductCodeIn(productCodes);

        Map<String,ProductCode> productCodeMap = productCodesEntity.stream()
                .collect(Collectors.toMap(ProductCode::getProductCode, Function.identity()));

        ProductSend productSend = ProductSend.builder()
                .sendCode(generalService.generateProductSendCode())
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .isDeleted(false)
                .status(ProductStatus.PENDING.toString())
                .build();
        productSendRepository.save(productSend);

        Map<String,Integer> productQuantityDeduce = new HashMap<>();
        List<Product> listSave = new ArrayList<>();
        for (PreOrderDetail preOrderDetail : preOrderDetailList) {
            //cập nhật trạng thái đang vận chuyển cho preorderdetail vận chuyển
            preOrderDetail.setStatus(PreOrderStatus.REQUEST_SEND.toString());
            ProductCode productCode = productCodeMap.get(preOrderDetail.getProductCode());

            //tạo các bản ghi ở chi nhánh con nhưng chưa active
            Product productSendToBranch = Product.builder()
                    .productCode(productCode.getProductCode())
                    .productName(productCode.getProductName())
                    .price(productCode.getPrice())
                    .imageSource(productCode.getImageSource())
                    .isCurrent(true)
                    .createdBy(generalService.getCurrentUser().getUsername())
                    .createdDate(LocalDateTime.now())
                    .isDeleted(false)
                    .categoryId(productCode.getCategoryId())
//                    .productionBatch(productCode.getProductionBatch())
                    .productSend(productSend.getSendId())
                    .status(ProductStatus.PENDING.toString())
                    .startDate(LocalDate.now())
                    .endDate(LocalDate.now().plusDays(productCode.getNumberDate()))
                    .branchId(branchId)
                    .quantity(requestSendProduct.getRealQuantitySend().get(preOrderDetail.getPreorderDetailId()))
                    .preOrderDetailId(preOrderDetail.getPreorderDetailId())
                    .build();

            //thêm vào map để xử lý trừ đi sản phẩm trong kho
            productQuantityDeduce.put(productCode.getProductCode()
                    ,requestSendProduct.getRealQuantitySend().get(preOrderDetail.getPreorderDetailId()));

            listSave.add(productSendToBranch);
        }
        productRepository.saveAll(listSave);

        preOrderDetailRepository.saveAll(preOrderDetailList);

        Set<Long> preorderIds = preOrderDetailList.stream()
                .map(p -> p.getPreorderId())
                .collect(Collectors.toSet());

        List<PreOrder> preOrders = preOrderRepository.findAllById(preorderIds);

        // Update status cho PreOrder
        for (PreOrder preOrder : preOrders) {
            preOrder.setStatus(PreOrderStatus.REQUEST_SEND.toString());
        }

        preOrderRepository.saveAll(preOrders);

        //trừ sản phẩm trong kho đi khi chuyển chi nhánh
        transactionDeduceProductInHQ(productQuantityDeduce);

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

    @Transactional
    protected void transactionDeduceProductInHQ(Map<String, Integer> productQuantityDeduce) {

        List<String> productCodes = productQuantityDeduce.keySet().stream().toList();

        // Lấy toàn bộ sản phẩm nhưng phải ORDER BY createdAt ASC để FIFO
        List<Product> productListInHQ =
                productRepository.findAllByIsDeletedIsFalseAndBranchIdAndStatusAndEndDateAfterAndProductCodeInOrderByCreatedDateAsc(1L,ProductStatus.APPROVED.toString(),LocalDate.now(), productCodes);

        // Group theo productCode để dễ xử lý
        Map<String, List<Product>> groupByCode = productListInHQ.stream()
                .collect(Collectors.groupingBy(Product::getProductCode));

        List<Product> listSave = new ArrayList<>();
        for (String code : productCodes) {
            Integer needDeduct = productQuantityDeduce.get(code); // Số lượng cần trừ
            List<Product> fifoList = groupByCode.getOrDefault(code, new ArrayList<>());

            for (Product p : fifoList) {
                if (needDeduct <= 0) break; // đã trừ xong

                int available = p.getQuantity();

                if (available >= needDeduct) {
                    // Bản ghi này đủ để trừ hết
                    p.setQuantity(available - needDeduct);
                    needDeduct = 0;
                } else {
                    // Bản ghi này không đủ → trừ hết và giảm số còn lại
                    p.setQuantity(0);
                    needDeduct -= available;
                }

                listSave.add(p);
            }

            productRepository.saveAll(listSave);
            // Nếu trừ xong nhưng số cần trừ vẫn > 0 → lỗi thiếu tồn kho
            if (needDeduct > 0) {
                throw new BadRequestException("Không đủ số lượng sản phẩm trong kho HQ: " + code);
            }
        }
    }

    @Override
    public ServiceResult<List<Product>> getProductSend(Long sendId) {
        List<Product> result = productRepository.findAllByProductSend(sendId);
        return ServiceResult.success(result,"get product send");
    }
}
