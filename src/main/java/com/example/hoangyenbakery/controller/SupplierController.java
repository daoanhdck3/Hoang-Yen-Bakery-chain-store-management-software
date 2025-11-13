package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.request.CreateSupplierReq;
import com.example.hoangyenbakery.entity.dto.request.SearchDateReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateSupplierReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.SupplierService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/suppliers")
@AllArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // Get all suppliers (paginated)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = supplierService.getAllSuppliers(PageRequest.of(page, size));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get supplier by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getSupplierById(@PathVariable Long id) {
        ServiceResult<?> result = supplierService.getSupplierById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Create supplier
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createSupplier(@RequestBody CreateSupplierReq supplier) {
        ServiceResult<?> result = supplierService.createSupplier(supplier);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    // Update supplier
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateSupplier(@PathVariable Long id, @RequestBody UpdateSupplierReq supplier) {
        ServiceResult<?> result = supplierService.updateSupplier(id, supplier);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Soft delete supplier
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteSupplier(@PathVariable Long id) {
        ServiceResult<?> result = supplierService.deleteSupplier(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/search")
    public ResponseEntity<ServiceResult<Page<Supplier>>> searchSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String supplierCode,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String contactNumber,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
            ) {
        SearchDateReq searchDateReq = SearchDateReq.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        ServiceResult<Page<Supplier>> result = supplierService.searchSupplier(
                PageRequest.of(page, size), supplierCode, supplierName, address, contactNumber, email, searchDateReq
        );
        return ResponseEntity.ok(result);
    }

}
