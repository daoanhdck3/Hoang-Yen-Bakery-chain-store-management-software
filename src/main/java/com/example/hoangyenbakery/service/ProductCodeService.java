package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface ProductCodeService {
    ServiceResult<Page<ProductCode>> findAllProductCodes(int page, int size);
    ServiceResult<ProductCode> findByProductCodeId(Long productCodeId);
    ServiceResult<ProductCode> findByProductCode(String productCode);
    ServiceResult<ProductCode> findByProductName(String productName);

    ServiceResult<ProductCode> createProductCode(ProductCode productCode);
    ServiceResult<ProductCode> updateProductCode(Long productCodeId,ProductCode productCode);
    ServiceResult<String> deleteProductCode(Long productCodeId);
}
