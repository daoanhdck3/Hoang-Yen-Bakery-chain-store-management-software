package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.MaterialCategory;

import java.util.List;
import java.util.Optional;

public interface MaterialCategoryService {

    List<MaterialCategory> getAllCategories();

    Optional<MaterialCategory> getCategoryById(Long categoryId);

    MaterialCategory addCategory(MaterialCategory materialCategory);

    MaterialCategory updateCategory(Long categoryId, MaterialCategory categoryDetails);

    void deleteCategory(Long categoryId);
}
