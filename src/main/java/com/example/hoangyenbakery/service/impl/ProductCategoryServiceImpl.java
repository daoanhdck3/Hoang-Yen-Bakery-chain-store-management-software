package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.ProductCategory;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.request.product.ProductCategoryRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import com.example.hoangyenbakery.repository.ProductCategoryRepository;
import com.example.hoangyenbakery.service.ProductCategoryService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;
    private final EmployeeRepository employeeRepository;
    private final GeneralService generalService;

    @Override
    public ServiceResult<Page<ProductCategory>> getAllProductCategory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCategory> productCategory = productCategoryRepository.findAllByIsDeletedFalse(pageable);
        return ServiceResult.success(productCategory, "Fetched all active materials successfully");
    }

    @Override
    public ServiceResult<Page<ProductCategory>> getAllProductCategoryInBranch(int page, int size) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCategory> productCategory = productCategoryRepository.findAllByBranch(employee.getBranchId(), pageable);
        return ServiceResult.success(productCategory, "Fetched all active materials successfully");
    }

    @Override
    public ServiceResult<ProductCategory> getProductCategoryById(Long productCategoryId) {
        if (productCategoryId == null || productCategoryId <= 0)
            throw new RequestNullException("Invalid material ID");

        ProductCategory productCategory = productCategoryRepository.findByCategoryIdAndIsDeletedFalse(productCategoryId)
                .orElseThrow(() -> new NotFound("Material not found or deleted with ID: " + productCategoryId));

        return ServiceResult.success(productCategory, "Fetched material successfully");
    }

    @Override
    @Transactional
    public ServiceResult<ProductCategory> addProductCategory(ProductCategoryRequest request) {
        if(request == null){
            throw new RequestNullException("Invalid request");
        }
        if(request.getCategoryName() == null || request.getCategoryName().trim().isEmpty()){
            throw new RequestNullException("Invalid category name");
        }
        Optional<ProductCategory> existing = productCategoryRepository.findByCategoryName(request.getCategoryName().trim());
        if (existing.isPresent()) {
            return ServiceResult.fail(null, "This category name already exists.");
        }

        ProductCategory productCategory = new ProductCategory();
        productCategory.setCategoryName(request.getCategoryName());
        productCategory.setDescription(request.getDescription());
        productCategory = productCategoryRepository.save(productCategory);

        return ServiceResult.success(productCategory, "Add product category successfully");
    }

    @Override
    @Transactional
    public ServiceResult<ProductCategory> updateProductCategory(Long productCategoryId, ProductCategoryRequest request) {
        if (productCategoryId == null || productCategoryId <= 0)
            throw new RequestNullException("Invalid material ID");
        if(request == null){
            throw new RequestNullException("Invalid request");
        }
        if(request.getCategoryName() == null || request.getCategoryName().trim().isEmpty()){
            throw new RequestNullException("Invalid category name");
        }
        ProductCategory productCategory = productCategoryRepository.findByCategoryIdAndIsDeletedFalse(productCategoryId)
                .orElseThrow(() -> new NotFound("Product category not found or deleted with ID: " + productCategoryId));
        productCategory.setCategoryName(request.getCategoryName());
        productCategory.setDescription(request.getDescription());
        productCategory = productCategoryRepository.save(productCategory);
        return ServiceResult.success(productCategory, "Update product category successfully");
    }

    @Override
    @Transactional
    public ServiceResult<Void> deleteProductCategory(Long id) {
        ProductCategory productCategory = productCategoryRepository.findProductCategoryByCategoryIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFound("Product category Not Found"));

        productCategory.setIsDeleted(true);
        productCategoryRepository.save(productCategory);

        return ServiceResult.deleteSuccess("Customer deleted successfully");
    }

}
