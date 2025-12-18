package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.dto.request.CreateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.ProductCodeRepository;
import com.example.hoangyenbakery.service.CloudinaryService;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class ProductCodeServiceImpl implements ProductCodeService {

    private final ProductCodeRepository productCodeRepository;
    private final GeneralService generalService;
    private final CloudinaryService cloudinaryService;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public ServiceResult<Page<ProductCode>> findAllProductCodes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("productCodeId").descending());
        Page<ProductCode> productCodes = productCodeRepository.findByIsDeletedIsFalse(pageable);
        return ServiceResult.success(productCodes, "Get All Product Codes Successfully");
    }

    @Override
    public ServiceResult<ProductCode> findByProductCodeId(Long productCodeId) {
        ProductCode productCode = productCodeRepository.findByIsDeletedIsFalseAndProductCodeId(productCodeId)
                .orElseThrow(() -> new NotFound("Product Code Not Found"));
        return ServiceResult.success(productCode, "Get Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> findByProductCode(String productCode) {
        ProductCode productCode1 = productCodeRepository.findByIsDeletedIsFalseAndProductCode(productCode)
                .orElseThrow(() -> new NotFound("Product Code Not Found"));
        return ServiceResult.success(productCode1, "Get Product Code Successfully");
    }

    @Override
    public ServiceResult<List<ProductCode>> findByProductName(String productName) {
        List<ProductCode> productCode = productCodeRepository.findByIsDeletedIsFalseAndProductNameContainsIgnoreCase(productName);
        if (productCode.isEmpty()) {
            throw new NotFound("Product Name Not Found");
        } else return ServiceResult.success(productCode, "Get Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> createProductCode(CreateProductCodeReq request) {
        if (request == null) {
            return new ServiceResult<>(false, "Product request cannot be null", null, null);
        }
        if (request.getImageFile() == null || request.getImageFile().isEmpty()) {
            return new ServiceResult<>(false, "Image file cannot be empty", null, null);
        }
        String imageUrl;
        try {
            imageUrl = cloudinaryService.getImageUrlAfterUpload(request.getImageFile());
        } catch (Exception e) {
            return new ServiceResult<>(false, "Failed to upload image: " + e.getMessage(), null, null);
        }

        ProductCode productCodeSave = ProductCode.builder()
                .productCode(generalService.generateProductCode())
                .productName(request.getProductName())
                .price(request.getPrice())
                .createdAt(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getUsername())
                .minValue(request.getMinValue())
                .imageSource(imageUrl)
                .categoryId(request.getCategoryId())
                .isDeleted(false)
                .build();

        productCodeRepository.save(productCodeSave);
        return ServiceResult.success(productCodeSave, "Create Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> updateProductCode(Long productCodeId, UpdateProductCodeReq productCode) {
        ServiceResult<ProductCode> serviceResult = findByProductCodeId(productCodeId);

        ProductCode productCodeExist = serviceResult.getData();

        productCodeExist.setProductName(productCode.getProductName());
        productCodeExist.setPrice(productCode.getPrice());
        productCodeExist.setUpdatedAt(LocalDateTime.now());
        productCodeExist.setUpdatedBy(generalService.getCurrentUser().getUsername());

        productCodeRepository.save(productCodeExist);
        return ServiceResult.success(productCodeExist, "Update Product Code Successfully");
    }

    @Override
    public ServiceResult<String> deleteProductCode(Long productCodeId) {
        ServiceResult<ProductCode> serviceResult = findByProductCodeId(productCodeId);

        ProductCode productCodeExist = serviceResult.getData();

        productCodeExist.setIsDeleted(true);

        productCodeRepository.save(productCodeExist);
        return ServiceResult.deleteSuccess("Delete Product Code Successfully");
    }

    @Override
    public ServiceResult<List<ProductCode>> findByProductCode(List<String> productCodes) {
        List<ProductCode>  productCodeList = productCodeRepository.findByIsDeletedIsFalseAndProductCodeIn(productCodes);
        return ServiceResult.success(productCodeList,"Get ALl Product Code By Code");
    }

    // 🔍 Search Dynamic
    @Override
    public ServiceResult<Page<ProductCode>> searchProductCode(Pageable pageable,
                                                              String productCode,
                                                              String productName,
                                                              BigDecimal minPrice,
                                                              BigDecimal maxPrice,
                                                              LocalDateTime startDate,
                                                              LocalDateTime endDate) {

        StringBuilder sql = new StringBuilder("SELECT p FROM ProductCode p WHERE p.isDeleted = false");
        Map<String, Object> params = new HashMap<>();

        if (productCode != null && !productCode.isBlank()) {
            sql.append(" AND LOWER(p.productCode) LIKE LOWER(CONCAT('%', :productCode, '%'))");
            params.put("productCode", productCode);
        }

        if (productName != null && !productName.isBlank()) {
            sql.append(" AND LOWER(p.productName) LIKE LOWER(CONCAT('%', :productName, '%'))");
            params.put("productName", productName);
        }

        if (minPrice != null && maxPrice != null) {
            sql.append(" AND p.price BETWEEN :minPrice AND :maxPrice");
            params.put("minPrice", minPrice);
            params.put("maxPrice", maxPrice);
        }

        if (startDate != null && endDate != null) {
            sql.append(" AND p.createdAt BETWEEN :startDate AND :endDate");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        }

        sql.append(" ORDER BY p.createdAt DESC");

        Query query = entityManager.createQuery(sql.toString(), ProductCode.class);
        params.forEach(query::setParameter);

        int total = query.getResultList().size();
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<ProductCode> results = query.getResultList();
        Page<ProductCode> page = new PageImpl<>(results, pageable, total);

        if (results.isEmpty()) throw new NotFound("Không tìm thấy Product Code phù hợp");
        return ServiceResult.success(page, "Tìm kiếm Product Code thành công");
    }
}
