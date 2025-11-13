package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.dto.request.CreateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public interface ProductCodeService {
    ServiceResult<Page<ProductCode>> findAllProductCodes(int page, int size);
    ServiceResult<ProductCode> findByProductCodeId(Long productCodeId);
    ServiceResult<ProductCode> findByProductCode(String productCode);
    ServiceResult<List<ProductCode>> findByProductName(String productName);
    ServiceResult<ProductCode> createProductCode(CreateProductCodeReq productCode);
    ServiceResult<ProductCode> updateProductCode(Long productCodeId, UpdateProductCodeReq productCode);
    ServiceResult<String> deleteProductCode(Long productCodeId);
    ServiceResult<List<ProductCode>> findByProductCode(List<String> productCodes);

    // New search dynamic
    ServiceResult<Page<ProductCode>> searchProductCode(Pageable pageable,
                                                       String productCode,
                                                       String productName,
                                                       BigDecimal minPrice,
                                                       BigDecimal maxPrice,
                                                       LocalDateTime startDate,
                                                       LocalDateTime endDate);
}
