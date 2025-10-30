package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductCategory;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;

public interface ProductCategoryService {
    ServiceResult<Page<ProductCategory>> getAllProductCategory(int page, int size);

    ServiceResult<ProductCategory> getProductCategoryById(Long productCategoryId);
}
