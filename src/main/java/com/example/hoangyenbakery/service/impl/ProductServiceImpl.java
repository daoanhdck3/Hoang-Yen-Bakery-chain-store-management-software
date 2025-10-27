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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private GeneralService generalService;

    @Override
    public ServiceResult<Product> getProductById(Long id) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Product product = productRepository.findByProductId(id)
                .orElseThrow(() -> new NotFound("Product not found"));

        if (employee != null && employee.getBranchId() != null && employee.getBranchId() == product.getBranchId()) {
            return ServiceResult.success(product, "Get product by id successfully");
        } else return ServiceResult.fail("Not Found");
    }

    @Override
    public ServiceResult<Product> getProductByName(String name) {
        return null;
    }

    @Override
    public ServiceResult<List<Product>> getProductByBrand() {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        if (employee != null && employee.getBranchId() != null) {
            List<Product> result = productRepository.findByBranchIdAndIsDeletedFalse(employee.getBranchId());
            return ServiceResult.success(result, "Get product by id successfully");
        }else return ServiceResult.fail("Not Found");
    }

    @Override
    public ServiceResult<Product> getProductByCategoryId(Long categoryId) {
        return null;
    }
}
