package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.service.MaterialCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/material-categories")
public class MaterialCategoryController {

    @Autowired
    private MaterialCategoryService materialCategoryService;

    // Lấy tất cả danh mục nguyên liệu
    @GetMapping
    public List<MaterialCategory> getAllCategories() {
        return materialCategoryService.getAllCategories();
    }

    // Lấy danh mục nguyên liệu theo ID
    @GetMapping("/{categoryId}")
    public ResponseEntity<MaterialCategory> getCategoryById(@PathVariable Long categoryId) {
        Optional<MaterialCategory> category = materialCategoryService.getCategoryById(categoryId);
        return category.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Thêm mới danh mục nguyên liệu
    @PostMapping
    public MaterialCategory addCategory(@RequestBody MaterialCategory materialCategory) {
        return materialCategoryService.addCategory(materialCategory);
    }

    // Cập nhật danh mục nguyên liệu
    @PutMapping("/{categoryId}")
    public MaterialCategory updateCategory(@PathVariable Long categoryId, @RequestBody MaterialCategory categoryDetails) {
        return materialCategoryService.updateCategory(categoryId, categoryDetails);
    }

    // Xóa danh mục nguyên liệu (soft delete)
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId) {
        materialCategoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
