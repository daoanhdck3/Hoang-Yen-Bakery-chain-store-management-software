package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Supplier;
import com.example.hoangyenbakery.entity.dto.request.CreateSupplierReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateSupplierReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.SupplierService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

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
}
