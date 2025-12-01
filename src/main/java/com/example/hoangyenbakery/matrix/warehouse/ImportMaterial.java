package com.example.hoangyenbakery.matrix.warehouse;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.enums.MaterialStatus;
import com.example.hoangyenbakery.entity.enums.PurchaseOrderStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.MaterialCodeRepository;
import com.example.hoangyenbakery.repository.MaterialRepository;
import com.example.hoangyenbakery.repository.PurchaseOrderItemRepository;
import com.example.hoangyenbakery.repository.PurchaseOrderRepository;
import com.example.hoangyenbakery.service.PurchaseOrderItemService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * quản lý nhập nguyên liệu
 * */
@Component("IMPORT_MATERIAL")
@AllArgsConstructor
public class ImportMaterial implements ApprovalActionHandler {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final MaterialCodeRepository materialCodeRepository;
    private final GeneralMatrixService generalMatrixService;
    private final MaterialRepository materialRepository;

    /**
     * phê duyệt thì tạo thêm hàng material mới
     * */
    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);

        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(applications.getEntityId())
                .orElseThrow(() -> new NotFound("Purchase Order Not Found"));

        purchaseOrder.setStatus(PurchaseOrderStatus.APPROVED.toString());
        purchaseOrderRepository.save(purchaseOrder);

        List<PurchaseOrderItem> purchaseOrderItemList = purchaseOrderItemRepository.findAllByIsDeletedIsFalseAndPoId(purchaseOrder.getPoId());

        List<String> materialCodesString = purchaseOrderItemList.stream()
                .map(PurchaseOrderItem::getMaterialCode).
                collect(Collectors.toList());

        List<MaterialCode> materialCodes = materialCodeRepository.findByIsDeletedIsFalseAndMaterialCodeIn(materialCodesString);
        Map<String, MaterialCode> materialCodeMap = materialCodes.stream()
                .collect(Collectors.toMap(MaterialCode::getMaterialCode,
                        Function.identity()));

        List<Material> listSave = new ArrayList<>() ;

        for (PurchaseOrderItem purchaseOrderItem : purchaseOrderItemList) {
            MaterialCode materialCode = materialCodeMap.get(purchaseOrderItem.getMaterialCode());
            Material material = Material.builder()
                    .materialName(materialCode.getMaterialName())
                    .categoryId(materialCode.getCategoryId())
                    .imageSource(materialCode.getImageSource())
                    .unitOfMeasure(materialCode.getUom())
                    .status(MaterialStatus.AVAILABLE.toString())
                    .unitCost(materialCode.getPrice())
                    .createdAt(LocalDateTime.now())
                    .isDeleted(false)
                    .materialCode(materialCode.getMaterialCode())
                    .supplierId(purchaseOrderItem.getSupplierId())
                    .supplierName(purchaseOrderItem.getSupplierName())
                    .quantity(purchaseOrderItem.getQuantityReceived().
                            subtract(purchaseOrderItem.getQuantityMinus())) //trừ đi số lượng còn thiếu của sản xuất trước
                    .quantityImport(purchaseOrderItem.getQuantityReceived())
                    .categoryName(materialCode.getCategoryName())
                    .build();

            listSave.add(material);
        }

        materialRepository.saveAll(listSave);

    }

    /**
     * reject thì chỉ cần reject ở bên các đơn là được
     * */
    @Override
    public void onRejected(Long recordId) {

    }
}
