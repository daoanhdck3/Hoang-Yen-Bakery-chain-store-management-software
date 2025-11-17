package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.PurchaseOrder;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.PurchaseOrderRepository;
import com.example.hoangyenbakery.service.PurchaseOrderService;
import com.example.hoangyenbakery.utils.PdfService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@AllArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PdfService pdfService;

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
}
