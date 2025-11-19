package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.PurchaseOrderItem;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public interface PurchaseOrderItemService {
    ServiceResult<Page<PurchaseOrderItem>> getAll(int page, int size);
    ServiceResult<PurchaseOrderItem> getById(Long id);


    // Search bằng materialCode KHÔNG dùng materialId
    ServiceResult<Page<PurchaseOrderItem>> searchItems(int page, int size ,
                                                       Long poId,
                                                       String materialCode,
                                                       LocalDateTime startDate,
                                                       LocalDateTime endDate);

    ServiceResult<Page<PurchaseOrderItem>> getPoItems(String poNumber, int page, int size);

}
