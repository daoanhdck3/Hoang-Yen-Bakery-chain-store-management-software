package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.MaterialCode;
import com.example.hoangyenbakery.entity.dto.request.CreateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateMaterialCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.MaterialCodeService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/material-codes")
@AllArgsConstructor
public class MaterialCodeController {

    private final MaterialCodeService materialCodeService;

    // Get all (paginated)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllMaterialCodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<MaterialCode>> result = materialCodeService.getAll(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getMaterialCodeById(@PathVariable Long id) {
        ServiceResult<?> result = materialCodeService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Dynamic Search API
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> searchMaterialCodes(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = materialCodeService.searchMaterialCode(
                PageRequest.of(page, size), code, name, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Create new
    @PostMapping
    public ResponseEntity<ApiResponse<?>> addMaterialCode(@RequestBody CreateMaterialCodeReq materialCode) {
        ServiceResult<?> result = materialCodeService.add(materialCode);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateMaterialCode(
            @PathVariable Long id, @RequestBody UpdateMaterialCodeReq details) {
        ServiceResult<?> result = materialCodeService.update(id, details);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteMaterialCode(@PathVariable Long id) {
        ServiceResult<?> result = materialCodeService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get by created date range
    @GetMapping("/createdBetween")
    public ResponseEntity<ApiResponse<?>> getByCreatedBetween(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end) {
        ServiceResult<?> result = materialCodeService.getCreatedBetween(start, end);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
