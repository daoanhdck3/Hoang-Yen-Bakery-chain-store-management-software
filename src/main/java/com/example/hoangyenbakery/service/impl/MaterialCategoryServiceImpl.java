package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.repository.MaterialCategoryRepository;
import com.example.hoangyenbakery.service.MaterialCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MaterialCategoryServiceImpl implements MaterialCategoryService {

    @Autowired
    private MaterialCategoryRepository materialCategoryRepository;

    @Override
    public List<MaterialCategory> getAllCategories() {
        return materialCategoryRepository.findAll();
    }

    @Override
    public Optional<MaterialCategory> getCategoryById(Long categoryId) {
        return materialCategoryRepository.findById(categoryId);
    }

    @Override
    public MaterialCategory addCategory(MaterialCategory materialCategory) {
        return materialCategoryRepository.save(materialCategory);
    }

    @Override
    public MaterialCategory updateCategory(Long categoryId, MaterialCategory categoryDetails) {
        MaterialCategory materialCategory = materialCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        materialCategory.setCategoryName(categoryDetails.getCategoryName());
        materialCategory.setDescription(categoryDetails.getDescription());
        materialCategory.setUpdatedAt(categoryDetails.getUpdatedAt());
        return materialCategoryRepository.save(materialCategory);
    }

    @Override
    public void deleteCategory(Long categoryId) {
        MaterialCategory materialCategory = materialCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        materialCategory.setIsDeleted(true);
        materialCategoryRepository.save(materialCategory);
    }
}
