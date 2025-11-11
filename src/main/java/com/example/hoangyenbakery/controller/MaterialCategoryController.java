package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.MaterialCategoryService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/material-categories")
@AllArgsConstructor
public class MaterialCategoryController {

    private final MaterialCategoryService materialCategoryService;

    // Get all or search simple
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        ServiceResult<?> result = materialCategoryService.getAllCategories(PageRequest.of(page, size), search);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // 🔍 Advanced search
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> searchCategories(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<?> result = materialCategoryService.searchCategories(
                PageRequest.of(page, size), name, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // CRUD
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getCategoryById(@PathVariable Long id) {
        ServiceResult<?> result = materialCategoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addCategory(@RequestBody MaterialCategory category) {
        ServiceResult<?> result = materialCategoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateCategory(@PathVariable Long id, @RequestBody MaterialCategory category) {
        ServiceResult<?> result = materialCategoryService.updateCategory(id, category);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteCategory(@PathVariable Long id) {
        ServiceResult<?> result = materialCategoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
