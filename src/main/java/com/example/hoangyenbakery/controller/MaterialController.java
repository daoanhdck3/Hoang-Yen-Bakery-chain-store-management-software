package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Material;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.MaterialService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/materials")
@AllArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    // Get all materials (paginated)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllMaterials(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<?> result = materialService.getAllMaterials(PageRequest.of(page, size));
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get material by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getMaterialById(@PathVariable Long id) {
        ServiceResult<?> result = materialService.getMaterialById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/code/{materialCode}")
    public ResponseEntity<ApiResponse<Page<Material>>> getAllMaterialsByMaterialCode(
            @PathVariable String materialCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<Material>> serviceResult = materialService.getMaterialByMaterialCode(materialCode,page, size);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(serviceResult.getData(), serviceResult.getMessage()));
    }

    // Create new material
    @PostMapping
    public ResponseEntity<ApiResponse<?>> addMaterial(@RequestBody CreateMaterialReq material) {
        ServiceResult<?> result = materialService.addMaterial(material);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    // Update material
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateMaterial(@PathVariable Long id, @RequestBody Material details) {
        ServiceResult<?> result = materialService.updateMaterial(id, details);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteMaterial(@PathVariable Long id) {
        ServiceResult<?> result = materialService.deleteMaterial(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Search by name
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> searchByName(@RequestParam String name) {
        ServiceResult<?> result = materialService.searchMaterialsByName(name);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get by status
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<?>> getByStatus(@RequestParam String status) {
        ServiceResult<?> result = materialService.getMaterialsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get by status + quantity
    @GetMapping("/status/quantity")
    public ResponseEntity<ApiResponse<?>> getByStatusAndQuantity(
            @RequestParam String status, @RequestParam BigDecimal quantity) {
        ServiceResult<?> result = materialService.getMaterialsByStatusAndQuantity(status, quantity);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Low stock warning
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<?>> getLowStockMaterials() {
        ServiceResult<?> result = materialService.getLowStockMaterials();
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get by created date range
    @GetMapping("/createdBetween")
    public ResponseEntity<ApiResponse<?>> getByCreatedBetween(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end) {
        ServiceResult<?> result = materialService.getMaterialsCreatedBetween(start, end);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PutMapping("/update-quantity")
    public ResponseEntity<ApiResponse<List<Material>>> updateProductQuantity(@RequestBody Map<String, BigDecimal> realQuantityMaterial) {
        ServiceResult<List<Material>> result = materialService.updateQuantityMaterial(realQuantityMaterial);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
        }
    }
}
