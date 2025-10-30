package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.service.ProductService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final EmployeeRepository employeeRepository;
    private final GeneralService generalService;

    @Override
    public ServiceResult<Product> getProductById(Long id) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Product product = productRepository.findByProductId(id)
                .orElseThrow(() -> new NotFound("Product not found"));

        if (employee != null && employee.getBranchId() != null && employee.getBranchId() == product.getBranchId()) {
            return ServiceResult.success(product, "Get product by id successfully");
        } else throw new NotFound("Product not found");
    }

    @Override
    public ServiceResult<Product> getProductByName(String name) {
        return null;
    }

    @Override
    public ServiceResult<Page<Product>> getProductByBrand(int page, int size) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> result = productRepository.findByBranchIdAndIsDeletedFalse(employee.getBranchId(), pageable);

        return ServiceResult.success(result, "Get products by branch successfully");
    }

    @Override
    public ServiceResult<Product> getProductByCategoryId(Long categoryId) {
        return null;
    }
}
