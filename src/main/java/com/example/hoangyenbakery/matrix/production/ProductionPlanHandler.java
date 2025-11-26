package com.example.hoangyenbakery.matrix.production;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.jpa.MaterialCountDto;
import com.example.hoangyenbakery.entity.dto.response.MaterialForProductionDto;
import com.example.hoangyenbakery.entity.enums.PlanStatus;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.entity.enums.PurchaseOrderStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component("PRODUCTION_PLAN_HANDLER")
@AllArgsConstructor
public class ProductionPlanHandler implements ApprovalActionHandler {

    private final GeneralMatrixService  generalMatrixService;
    private final ProductionPlanRepository productionPlanRepository;
    private final MaterialForProductionRepository materialForProductionRepository;
    private final MaterialRepository materialRepository;
    private final MaterialCodeRepository materialCodeRepository;
    private final GeneralService generalService;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final ProductionPlanDetailRepository productionPlanDetailRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;
    /**
     * khi duyệt thì check tồn kho và tạo luôn yêu cầu mua đơn hàng
     * */
    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
//        ProductionPlan plan = (ProductionPlan) generalMatrixService.getEntityObject(applications.getId());
        ProductionPlan plan = productionPlanRepository.findByPlanId(applications.getEntityId())
                .orElseThrow(() -> new NotFound("Not found production plan"));

        plan.setStatus(PlanStatus.APPROVE.toString());

        productionPlanRepository.save(plan);

        List<ProductionPlanDetail> planDetailList = productionPlanDetailRepository.findByPlanId(plan.getPlanId());
        List<Long> preorderDetailId = planDetailList.stream()
                .map(ProductionPlanDetail::getPreorderId)
                .collect(Collectors.toList());

        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllById(preorderDetailId);
        List<PreOrderDetail> listSave = new ArrayList<>();
        for (PreOrderDetail preOrderDetail : preOrderDetailList) {
            preOrderDetail.setStatus(PreOrderStatus.WAIT_TO_PRODUCTION.toString());

            listSave.add(preOrderDetail);
        }
        preOrderDetailRepository.saveAll(listSave);

        //danh sách nguyên liệu cho sản xuất
        List<MaterialForProductionDto> materialForProductionList = materialForProductionRepository
                .findListMaterialForProduction(plan.getPlanId());

        //danh sách mã nguyên lệu sản xuất
        List<String> materialCodes = materialForProductionList.stream()
                .map(MaterialForProductionDto::getMaterialCode)
                .toList();

        //tính toán só lượng hàng còn lại trong kho
        List<MaterialCountDto> materialExists = materialRepository.findAllActiveByMaterialCodeIn(materialCodes);

        //map số materialCode = số lượng tồn kho
        Map<String, BigDecimal> materialExistsMap = materialExists.stream()
                .collect(Collectors.toMap(MaterialCountDto::getMaterialCode,
                                          MaterialCountDto::getTotalQuantity));

        //lấy ra danh sách materialCode(entity)
        List<MaterialCode> materialCodeList = materialCodeRepository.findAllByIsDeletedIsFalseAndMaterialCodeIn(materialCodes);

        //map materialcode với code
        Map<String, MaterialCode> materialCodeMap = materialCodeList.stream()
                .collect(Collectors.toMap(MaterialCode::getMaterialCode,
                                          Function.identity()));

        List<PurchaseOrderItem> purchaseOrderItemList = new ArrayList<>();

        for (MaterialForProductionDto item : materialForProductionList) {
            if (materialExistsMap.get(item.getMaterialCode())
                    .subtract(item.getTotalMaterialRequest())
                    .compareTo(materialCodeMap.get(item.getMaterialCode()).getMinValue()) < 0) {

                PurchaseOrderItem pi = PurchaseOrderItem.builder()
                        .materialCode(item.getMaterialCode())
                        .quantityOrdered(materialCodeMap.get(item.getMaterialCode()).getBatchRecive())
                        .unitPrice(materialCodeMap.get(item.getMaterialCode()).getPrice())
                        .subTotal(materialCodeMap.get(item.getMaterialCode()).getBatchRecive()
                                .multiply(materialCodeMap.get(item.getMaterialCode()).getPrice()))
                        .uom(item.getUnit())
                        .materialName(item.getMaterialName())
                        .createdDate(LocalDateTime.now())
                        .createdBy(generalService.getCurrentUser().getUsername())
                        .isDeleted(false)
                        .build();

                purchaseOrderItemList.add(pi);
            }
        }

        if (!purchaseOrderItemList.isEmpty()) {
            PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                    .poNumber(generalService.generatePOCode())
                    .orderDate(LocalDate.now())
                    .status(PurchaseOrderStatus.CREATED.toString())
                    .totalAmount(BigDecimal.ZERO)
                    .createdBy(generalService.getCurrentUser().getUsername())
                    .createdDate(LocalDateTime.now())
                    .isDeleted(false)
                    .build();

            // Lưu order → poId được tạo
            purchaseOrderRepository.save(purchaseOrder);

            BigDecimal totalAmount = BigDecimal.ZERO;

            for (PurchaseOrderItem item : purchaseOrderItemList) {
                // Set poId tại đây
                item.setPoId(purchaseOrder.getPoId());

                totalAmount = totalAmount.add(item.getSubTotal());
            }

            // Cập nhật totalAmount
            purchaseOrder.setTotalAmount(totalAmount);
            purchaseOrderRepository.save(purchaseOrder);

            purchaseOrderItemRepository.saveAll(purchaseOrderItemList);
        }

        //TODO: thêm gửi mail đến WHMANAGER Thông báo cần nhập nguyên liệu
    }

    @Override
    public void onRejected(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
//        ProductionPlan plan = (ProductionPlan) generalMatrixService.getEntityObject(applications.getId());
        ProductionPlan plan = productionPlanRepository.findByPlanId(applications.getEntityId())
                .orElseThrow(() -> new NotFound("Not found production plan"));

        plan.setStatus(PlanStatus.REJECT.toString());

        productionPlanRepository.save(plan);
    }
}
