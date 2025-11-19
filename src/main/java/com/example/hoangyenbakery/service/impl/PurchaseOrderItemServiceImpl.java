package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.PurchaseOrder;
import com.example.hoangyenbakery.entity.PurchaseOrderItem;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.PurchaseOrderItemRepository;
import com.example.hoangyenbakery.repository.PurchaseOrderRepository;
import com.example.hoangyenbakery.service.PurchaseOrderItemService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class PurchaseOrderItemServiceImpl implements PurchaseOrderItemService {

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    @Override
    public ServiceResult<Page<PurchaseOrderItem>> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<PurchaseOrderItem> purchaseOrderItems = purchaseOrderItemRepository.findAllByIsDeletedIsFalse(pageable);
        if (purchaseOrderItems.isEmpty()) throw new NotFound("Not found");

        return ServiceResult.success(purchaseOrderItems,"getALl po item");
    }

    @Override
    public ServiceResult<PurchaseOrderItem> getById(Long id) {
        return null;
    }

    @Override
    public ServiceResult<Page<PurchaseOrderItem>> searchItems(int page, int size, Long poId, String materialCode,
                                                              LocalDateTime startDate, LocalDateTime endDate) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());

        Page<PurchaseOrderItem> result = purchaseOrderItemRepository.searchItems(
                poId, materialCode, startDate, endDate, pageable
        );

        if (result.isEmpty()) {
            throw new NotFound("No purchase order items found with given filters");
        }

        return ServiceResult.success(result, "Fetched purchase order items successfully");
    }

    @Override
    public ServiceResult<Page<PurchaseOrderItem>> getPoItems(String poNumber, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByPoNumber(poNumber).orElseThrow(() -> new NotFound("Not found"));
        Page<PurchaseOrderItem> result = purchaseOrderItemRepository.findAllByIsDeletedIsFalseAndPoId(purchaseOrder.getPoId(), pageable);
        if (result.isEmpty()) throw new NotFound("Not found");

        return ServiceResult.success(result, "Fetched purchase order items successfully");
    }
}
