package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductService {
    ServiceResult<Product> getProductById(Long id);
    ServiceResult<Product> getProductByName(String name);
    ServiceResult<Page<Product>> getProductByBrand(int page, int size);
    ServiceResult<Product> getProductByCategoryId(Long categoryId);

}
