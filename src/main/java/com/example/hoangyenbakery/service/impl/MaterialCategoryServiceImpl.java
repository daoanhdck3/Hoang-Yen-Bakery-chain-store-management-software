package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.MaterialCategory;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.MaterialCategoryRepository;
import com.example.hoangyenbakery.service.MaterialCategoryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MaterialCategoryServiceImpl implements MaterialCategoryService {

    private final MaterialCategoryRepository materialCategoryRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ServiceResult<Page<MaterialCategory>> getAllCategories(Pageable pageable, String search) {
        Page<MaterialCategory> categories;

        if (search != null && !search.trim().isEmpty()) {
            categories = materialCategoryRepository.searchByName(search, pageable);
            return ServiceResult.success(categories, "Fetched categories by search successfully");
        } else {
            categories = materialCategoryRepository.findAllActive(pageable);
            return ServiceResult.success(categories, "Fetched active categories successfully");
        }
    }

    @Override
    public ServiceResult<MaterialCategory> getCategoryById(Long id) {
        if (id == null || id <= 0) throw new RequestNullException("Invalid category ID");

        MaterialCategory category = materialCategoryRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Category not found or deleted with ID: " + id));
        return ServiceResult.success(category, "Fetched category successfully");
    }

    @Override
    public ServiceResult<MaterialCategory> addCategory(MaterialCategory category) {
        if (category == null) throw new RequestNullException("Category data cannot be null");

        if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty())
            throw new RequestNullException("Category name cannot be empty");

        if (materialCategoryRepository.existsByCategoryNameIgnoreCase(category.getCategoryName()))
            throw new ResourceExistException("Category already exists: " + category.getCategoryName());

        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        category.setIsDeleted(false);

        MaterialCategory saved = materialCategoryRepository.save(category);
        return ServiceResult.success(saved, "Category created successfully");
    }

    @Override
    public ServiceResult<MaterialCategory> updateCategory(Long id, MaterialCategory categoryDetails) {
        MaterialCategory existing = materialCategoryRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Category not found with ID: " + id));

        if (categoryDetails.getCategoryName() != null && !categoryDetails.getCategoryName().trim().isEmpty()) {
            if (!categoryDetails.getCategoryName().equalsIgnoreCase(existing.getCategoryName()) &&
                    materialCategoryRepository.existsByCategoryNameIgnoreCase(categoryDetails.getCategoryName())) {
                throw new ResourceExistException("Category name already exists: " + categoryDetails.getCategoryName());
            }
            existing.setCategoryName(categoryDetails.getCategoryName());
        }

        existing.setDescription(categoryDetails.getDescription());
        existing.setUpdatedAt(LocalDateTime.now());
        MaterialCategory updated = materialCategoryRepository.save(existing);

        return ServiceResult.success(updated, "Category updated successfully");
    }

    @Override
    public ServiceResult<String> deleteCategory(Long id) {
        MaterialCategory existing = materialCategoryRepository.findActiveById(id)
                .orElseThrow(() -> new NotFound("Category not found or already deleted"));

        existing.setIsDeleted(true);
        existing.setUpdatedAt(LocalDateTime.now());
        materialCategoryRepository.save(existing);

        return ServiceResult.success("Category deleted successfully", "Success");
    }

    // Dynamic Search (searchSupplier style)
    @Override
    public ServiceResult<Page<MaterialCategory>> searchCategories(Pageable pageable,
                                                                  String categoryName,
                                                                  LocalDateTime startDate,
                                                                  LocalDateTime endDate) {

        StringBuilder sql = new StringBuilder("SELECT c FROM MaterialCategory c WHERE c.isDeleted = false");
        Map<String, Object> params = new HashMap<>();

        if (categoryName != null && !categoryName.isBlank()) {
            sql.append(" AND LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :categoryName, '%'))");
            params.put("categoryName", categoryName);
        }

        if (startDate != null && endDate != null) {
            sql.append(" AND c.createdAt BETWEEN :startDate AND :endDate");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        }

        sql.append(" ORDER BY c.createdAt DESC");

        Query query = entityManager.createQuery(sql.toString(), MaterialCategory.class);
        params.forEach(query::setParameter);

        int total = query.getResultList().size();
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<MaterialCategory> results = query.getResultList();
        Page<MaterialCategory> page = new PageImpl<>(results, pageable, total);

        if (results.isEmpty()) throw new NotFound("Không tìm thấy danh mục phù hợp");
        return ServiceResult.success(page, "Tìm kiếm danh mục thành công");
    }
}
