package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface MaterialCategoryService {
    ServiceResult<Page<MaterialCategory>> getAllCategories(Pageable pageable, String search);
    ServiceResult<MaterialCategory> getCategoryById(Long id);
    ServiceResult<MaterialCategory> addCategory(MaterialCategory category);
    ServiceResult<MaterialCategory> updateCategory(Long id, MaterialCategory category);
    ServiceResult<String> deleteCategory(Long id);

    //New dynamic search
    ServiceResult<Page<MaterialCategory>> searchCategories(Pageable pageable,
                                                           String categoryName,
                                                           LocalDateTime startDate,
                                                           LocalDateTime endDate);
}
