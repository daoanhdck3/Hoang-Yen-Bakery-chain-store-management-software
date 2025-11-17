package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.PurchaseOrder;
import com.example.hoangyenbakery.entity.dto.request.ImportPurchaseOrderReq;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public interface PurchaseOrderService {
    ServiceResult<Page<PurchaseOrder>> getAll(int page, int size);
    ServiceResult<PurchaseOrder> getById(Long poId);
    ServiceResult<PurchaseOrder> getByPoNumber(String poNumber);

    ServiceResult<Page<PurchaseOrder>> searchPurchaseOrders(int page, int sze,
                                                            String poNumber,
                                                            BigDecimal minTotal,
                                                            BigDecimal maxTotal,
                                                            LocalDate startDate,
                                                            LocalDate endDate);

    ServiceResult<PdfFileDto> printPurchaseOrder(Long poId);

    //nhập hàng
    ServiceResult<PurchaseOrder> addPurchaseOrder(ImportPurchaseOrderReq importPurchaseOrderReq);
}
