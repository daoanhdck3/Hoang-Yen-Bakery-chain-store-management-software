package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.ResourceExistException;
import com.example.hoangyenbakery.repository.ProductCodeRepository;
import com.example.hoangyenbakery.service.ProductCodeService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ProductCodeServiceImpl implements ProductCodeService {

    @Autowired
    private ProductCodeRepository productCodeRepository;
    @Autowired
    private GeneralService generalService;

    @Override
    public ServiceResult<Page<ProductCode>> findAllProductCodes(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("productCodeId").descending());
        Page<ProductCode> productCodes = productCodeRepository.findByIsDeletedIsFalse(pageable);
        return ServiceResult.success(productCodes,"Get All Product Codes Successfully");
    }

    @Override
    public ServiceResult<ProductCode> findByProductCodeId(Long productCodeId) {
        ProductCode productCode = productCodeRepository.findByIsDeletedIsFalseAndProductCodeId(productCodeId)
                .orElseThrow(()-> new NotFound("Product Code Not Found"));
        return ServiceResult.success(productCode,"Get Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> findByProductCode(String productCode) {
        ProductCode productCode1 = productCodeRepository.findByIsDeletedIsFalseAndProductCode(productCode)
                .orElseThrow(()-> new NotFound("Product Code Not Found"));
        return ServiceResult.success(productCode1,"Get Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> findByProductName(String productName) {
        ProductCode productCode = productCodeRepository.findByIsDeletedIsFalseAndProductNameIgnoreCase(productName)
                .orElseThrow(()-> new NotFound("Product Code Not Found"));
        return ServiceResult.success(productCode,"Get Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> createProductCode(ProductCode productCode) {
        if (findByProductCode(productCode.getProductCode()).getData() != null) throw  new ResourceExistException("Product Code Already Exist");

        ProductCode productCodeSave = ProductCode.builder()
                .productCode(productCode.getProductCode())
                .productName(productCode.getProductName())
                .price(productCode.getPrice())
                .createdAt(LocalDateTime.now())
                .createdBy(generalService.getCurrentUser().getUsername())
                .isDeleted(false)
                .build();

        productCodeRepository.save(productCodeSave);
        return ServiceResult.success(productCodeSave,"Create Product Code Successfully");
    }

    @Override
    public ServiceResult<ProductCode> updateProductCode(Long productCodeId, ProductCode productCode) {
        ServiceResult<ProductCode> serviceResult = findByProductCodeId(productCodeId);

        ProductCode productCodeExist = serviceResult.getData();

        findByProductCode(productCode.getProductCode());

        productCodeExist.setProductName(productCode.getProductName());
        productCodeExist.setPrice(productCode.getPrice());
        productCodeExist.setUpdatedAt(LocalDateTime.now());
        productCodeExist.setUpdatedBy(generalService.getCurrentUser().getUsername());

        productCodeRepository.save(productCodeExist);
        return ServiceResult.success(productCodeExist,"Update Product Code Successfully");
    }

    @Override
    public ServiceResult<String> deleteProductCode(Long productCodeId) {
        ServiceResult<ProductCode> serviceResult = findByProductCodeId(productCodeId);

        ProductCode productCodeExist = serviceResult.getData();

        productCodeExist.setIsDeleted(true);

        productCodeRepository.save(productCodeExist);
        return ServiceResult.deleteSuccess("Delete Product Code Successfully");
    }
}
