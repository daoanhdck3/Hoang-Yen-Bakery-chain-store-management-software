package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.MaterialCategoryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/material-categories")
public class MaterialCategoryController {

    private final MaterialCategoryService materialCategoryService;

    public MaterialCategoryController(MaterialCategoryService materialCategoryService) {
        this.materialCategoryService = materialCategoryService;
    }

    // Get all categories (paginated)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search
            ) {

        ServiceResult<?> result = materialCategoryService.getAllCategories(PageRequest.of(page, size), search);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getCategoryById(@PathVariable Long id) {
        ServiceResult<?> result = materialCategoryService.getCategoryById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Create new category
    @PostMapping
    public ResponseEntity<ApiResponse<?>> addCategory(@RequestBody MaterialCategory category) {
        ServiceResult<?> result = materialCategoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    // Update category
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateCategory(@PathVariable Long id, @RequestBody MaterialCategory category) {
        ServiceResult<?> result = materialCategoryService.updateCategory(id, category);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    // Soft delete category
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteCategory(@PathVariable Long id) {
        ServiceResult<?> result = materialCategoryService.deleteCategory(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
