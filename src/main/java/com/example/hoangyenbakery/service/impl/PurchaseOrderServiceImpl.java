package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.PurchaseOrder;
import com.example.hoangyenbakery.entity.PurchaseOrderItem;
import com.example.hoangyenbakery.entity.dto.request.ImportPurchaseOrderReq;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.entity.enums.PurchaseOrderStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.MaterialCodeRepository;
import com.example.hoangyenbakery.repository.PurchaseOrderItemRepository;
import com.example.hoangyenbakery.repository.PurchaseOrderRepository;
import com.example.hoangyenbakery.service.PurchaseOrderService;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.PdfService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PdfService pdfService;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final GeneralService generalService;
    private final ApproveMatrixService approveMatrixService;
    private final MaterialCodeRepository materialCodeRepository;

    @Override
    public ServiceResult<Page<PurchaseOrder>> getAll(int page, int size ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findAllByIsDeletedIsFalse(pageable);
        if (purchaseOrders.isEmpty())
            throw new NotFound("No purchase orders found with given search criteria");
        return ServiceResult.success(purchaseOrders,"getAll purchaseOrders");
    }

    @Override
    public ServiceResult<PurchaseOrder> getById(Long poId) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByPoId(poId).orElseThrow(() -> new NotFound("Not found purchase order with id " + poId));

        return ServiceResult.success(purchaseOrder,"getById purchaseOrder");
    }

    @Override
    public ServiceResult<Page<PurchaseOrder>> searchPurchaseOrders(int page, int size, String poNumber,
                                                                   BigDecimal minTotal, BigDecimal maxTotal,
                                                                   LocalDate startDate, LocalDate endDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<PurchaseOrder> result = purchaseOrderRepository.searchPurchaseOrders(
                poNumber, minTotal, maxTotal, startDate, endDate, pageable
        );

        if (result.isEmpty())
            throw new NotFound("No purchase orders found with given search criteria");

        return ServiceResult.success(result, "Fetched purchase orders successfully");
    }

    @Override
    public ServiceResult<PdfFileDto> printPurchaseOrder(Long poId) {
        PurchaseOrder purchaseOrder = getById(poId).getData();
        String fileName = "phieu-nhap-hang-" + purchaseOrder.getPoNumber() + ".pdf";
        byte[] data = pdfService.generatePurchaseOrderPdf(poId,purchaseOrder.getCreatedBy());

        PdfFileDto result = new PdfFileDto(data,fileName);
        return ServiceResult.success(result,"Generate Phieu Xuat Pdf Successfully");
    }

    @Override
    public ServiceResult<PurchaseOrder> getByPoNumber(String poNumber) {
        PurchaseOrder result = purchaseOrderRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new NotFound("Not found purchase order with id " + poNumber));
        return ServiceResult.success(result,"getByPoNumber purchaseOrder");
    }

    /**
     * flow: nhập hàng
     * bước 1 tạo yêu cầu
     **/
    @Transactional
    @Override
    public ServiceResult<PurchaseOrder> addPurchaseOrder(ImportPurchaseOrderReq importPurchaseOrderReq) {
        PurchaseOrder purchaseOrder = getByPoNumber(importPurchaseOrderReq.getPoNumber()).getData();
        Map<Long, BigDecimal> poItemRealMap = importPurchaseOrderReq.getPoItemRealMap().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> Long.valueOf(e.getKey()),
                        Map.Entry::getValue
                ));

        List<PurchaseOrderItem> purchaseOrderItemList = purchaseOrderItemRepository.findAllByIsDeletedIsFalseAndPoId(purchaseOrder.getPoId());

        List<String> materialCodesString = purchaseOrderItemList.stream()
                .map(PurchaseOrderItem::getMaterialCode).
                collect(Collectors.toList());

        List<MaterialCode> materialCodes = materialCodeRepository.findByIsDeletedIsFalseAndMaterialCodeIn(materialCodesString);
        Map<String, MaterialCode> materialCodeMap = materialCodes.stream()
                .collect(Collectors.toMap(MaterialCode::getMaterialCode,
                        Function.identity()));

        List<PurchaseOrderItem> listSave = new ArrayList<>();
        for (PurchaseOrderItem item : purchaseOrderItemList) {
            MaterialCode materialCode = materialCodeMap.get(item.getMaterialCode());
            item.setQuantityReceived( poItemRealMap.get( item.getPoItemId() ) );
            item.setSubTotal(item.getUnitPrice().multiply( item.getQuantityReceived() ) );
            item.setModifiedBy(generalService.getCurrentUser().getDisplayName());
            item.setModifiedDate(LocalDateTime.now());
            item.setSupplierId(materialCode.getSupplierIdDefault());
            item.setSupplierName(materialCode.getSupplierName());

            listSave.add(item);
        }

        purchaseOrderItemRepository.saveAll(listSave);

        purchaseOrder.setStatus(PurchaseOrderStatus.PENDING.toString());
        purchaseOrderRepository.save(purchaseOrder);

        //taọ đơn đến warehouse manager
        Applications application = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Xác nhận nhập nguyên liệu")
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.WAREHOUSE_STAFF_TO_MANAGER.name())
                .entityId(purchaseOrder.getPoId())
                .entityName("com.example.hoangyenbakery.repository.PurchaseOrderRepository")
                .entityCode(purchaseOrder.getPoNumber())
                .beanName(ApprovalBeanName.IMPORT_MATERIAL.toString())
                .build();

        approveMatrixService.createRequest(application, ModuleCode.WAREHOUSE_STAFF_TO_MANAGER, ApprovalBeanName.IMPORT_MATERIAL);
        return ServiceResult.success(purchaseOrder,"Import Purchase Order Successfully");
    }
}
