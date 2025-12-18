package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.product.CreateProductBranchRequest;
import com.example.hoangyenbakery.entity.dto.request.product.ProductRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public interface ProductService {
    ServiceResult<Product> getProductById(Long id);
    ServiceResult<Product> getProductByName(String name);
    ServiceResult<List<Product>> addProductToBranch(CreateProductBranchRequest request);
    ServiceResult<Page<ProductResponse>> getProductByBranch(String productCode, String productName, Long categoryId,
                                                            Long branchId, int page, int size);
    ServiceResult<Product> getProductByCategoryId(Long categoryId);
    ServiceResult<Product> addProduct(ProductRequest request) throws IOException;
    ServiceResult<Product> updateProduct(Long id, ProductRequest request) throws IOException;
    ServiceResult<Void> deleteProduct(Long id);
    ServiceResult<Page<Product>> getAllProducts(int page, int size);
    ServiceResult<List<Product>> updateQuantityProduct(Map<String,Integer> realQuantityProduct);

}
