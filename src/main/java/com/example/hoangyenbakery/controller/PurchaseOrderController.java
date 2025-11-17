package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.PurchaseOrder;
import com.example.hoangyenbakery.entity.dto.request.ImportPurchaseOrderReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.PurchaseOrderService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/purchase-order")
@AllArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PurchaseOrder>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<PurchaseOrder>> result = purchaseOrderService.getAll(page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/{poId}")
    public ResponseEntity<ApiResponse<PurchaseOrder>> getById(@PathVariable Long poId) {

        ServiceResult<PurchaseOrder> result = purchaseOrderService.getById(poId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<PurchaseOrder>>> searchPurchaseOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String poNumber,
            @RequestParam(required = false) BigDecimal minTotal,
            @RequestParam(required = false) BigDecimal maxTotal,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        ServiceResult<Page<PurchaseOrder>> result =
                purchaseOrderService.searchPurchaseOrders(page,size, poNumber, minTotal, maxTotal, startDate, endDate);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/print/{poId}")
    public ResponseEntity<byte[]> print(@PathVariable Long poId) {

        ServiceResult<PdfFileDto> result = purchaseOrderService.printPurchaseOrder(poId);

        if (result.getData() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline().filename(result.getData().getFileName()).build()
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(result.getData().getData());
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<PurchaseOrder>> importPurchase(@RequestBody ImportPurchaseOrderReq importPurchaseOrderReq) {
        ServiceResult<PurchaseOrder> result = purchaseOrderService.addPurchaseOrder(importPurchaseOrderReq);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}

