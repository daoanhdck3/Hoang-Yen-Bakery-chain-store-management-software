package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.PurchaseOrderItem;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.PurchaseOrderItemService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/purchase-order-item")
@AllArgsConstructor
public class PurchaseOrderItemController {

    private final PurchaseOrderItemService purchaseOrderItemService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PurchaseOrderItem>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<PurchaseOrderItem>> result = purchaseOrderItemService.getAll(page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<ApiResponse<PurchaseOrderItem>> getById(@PathVariable Long id) {
//
//        ServiceResult<PurchaseOrderItem> result = purchaseOrderItemService.getById(id);
//
//        return ResponseEntity
//                .status(HttpStatus.OK)
//                .body(ApiResponse.success(result.getData(), result.getMessage()));
//    }

    @GetMapping("/po/{poNumber}")
    public ResponseEntity<ApiResponse<Page<PurchaseOrderItem>>> getPoItems(
            @PathVariable String poNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<PurchaseOrderItem>> result = purchaseOrderItemService.getPoItems(poNumber, page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<PurchaseOrderItem>>> searchItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long poId,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate
    ) {

        ServiceResult<Page<PurchaseOrderItem>> result =
                purchaseOrderItemService.searchItems(
                        page, size, poId, materialCode, startDate, endDate
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

}
