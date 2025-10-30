package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.ProductCategory;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.ProductCategoryRepository;
import com.example.hoangyenbakery.service.ProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;

    @Override
    public ServiceResult<Page<ProductCategory>> getAllProductCategory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCategory> productCategory = productCategoryRepository.findAllByIsDeletedFalse(pageable);
        return ServiceResult.success(productCategory, "Fetched all active materials successfully");
    }

    @Override
    public ServiceResult<ProductCategory> getProductCategoryById(Long productCategoryId) {
        if (productCategoryId == null || productCategoryId <= 0)
            throw new RequestNullException("Invalid material ID");

        ProductCategory productCategory = productCategoryRepository.findByCategoryId(productCategoryId)
                .orElseThrow(() -> new NotFound("Material not found or deleted with ID: " + productCategoryId));

        return ServiceResult.success(productCategory, "Fetched material successfully");
    }
}
