package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.product.CreateProductBranchRequest;
import com.example.hoangyenbakery.entity.dto.request.product.ProductRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.product.ProductResponse;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.CloudinaryService;
import com.example.hoangyenbakery.service.ProductService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductCodeRepository productCodeRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;
    private final GeneralService generalService;
    private final CloudinaryService cloudinaryService;
    @Override
    public ServiceResult<Product> getProductById(Long id) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        Product product = productRepository.findByProductId(id)
                .orElseThrow(() -> new NotFound("Product not found"));
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ADMIN"));

        if (isAdmin) {
            return ServiceResult.success(product, "Get product by id successfully (Admin)");
        }


        if (employee != null && employee.getBranchId() != null && employee.getBranchId() == product.getBranchId()) {
            return ServiceResult.success(product, "Get product by id successfully");
        } else throw new NotFound("Product not found");
    }

    @Override
    public ServiceResult<Product> getProductByName(String name) {
        return null;
    }

    @Override
    @Transactional
    public ServiceResult<List<Product>> addProductToBranch(CreateProductBranchRequest request) {

        User currentUser = generalService.getCurrentUser();
        if (request.getBranchId() == null || request.getBranchId() <= 0) {
            throw new NotFound("Branch not found");
        }

        Branch branch = branchRepository.findByBranchId(request.getBranchId())
                .orElseThrow(() -> new NotFound("Branch not found"));

        List<String> productCodeList = request.getProductCode();
        List<Product> productList = new ArrayList<>();
        for (String productCode : productCodeList) {

            ProductCode productCodeResult = productCodeRepository.findByProductCode(productCode)
                    .orElseThrow(() -> new NotFound("Product code not found: " + productCode));

            if (productRepository.existsByProductCodeAndBranchId(productCode, branch.getBranchId())) {
                continue;
            }
            Product product = new Product();
            product.setProductCode(productCode);
            product.setProductName(productCodeResult.getProductName());
            product.setPrice(productCodeResult.getPrice());
            product.setImageSource(productCodeResult.getImageSource());
            product.setCategoryId(productCodeResult.getCategoryId());
            product.setBranchId(branch.getBranchId());
            product.setCreatedBy(currentUser.getUsername());
            product.setCreatedDate(LocalDateTime.now());
            productList.add(product);
        }
        productRepository.saveAll(productList);
        return ServiceResult.success(productList, "Add product successfully");
    }

    @Override
    public ServiceResult<Page<ProductResponse>> getProductByBranch(String productCode, String productName,
                                                                   Long categoryId, Long branchId,
                                                                   int page, int size) {
        if(branchId == null) {
            User currentUser = generalService.getCurrentUser();
            Employee employee = employeeRepository.findByUserId(currentUser.getId());
            branchId = employee.getBranchId();
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<ProductResponse> result = productRepository.findProductsInWarehouseByBranch(
                branchId,
                productCode,
                productName,
                categoryId,
                pageable);

        return ServiceResult.success(result, "Get products by branch successfully");
    }

    @Override
    public ServiceResult<Product> getProductByCategoryId(Long categoryId) {
        return null;
    }

    @Override
    public ServiceResult<Product> addProduct(ProductRequest request) throws IOException {

        if (request == null) {
            return new ServiceResult<>(false, "Product request cannot be null", null, null);
        }

        if (request.getImageFile() == null || request.getImageFile().isEmpty()) {
            return new ServiceResult<>(false, "Image file cannot be empty", null, null);
        }

        if (request.getProductCode() == null || request.getProductCode().trim().isEmpty()) {
            return new ServiceResult<>(false, "Product code is required", null, null);
        }
        if (request.getProductName() == null || request.getProductName().trim().isEmpty()) {
            return new ServiceResult<>(false, "Product name is required", null, null);
        }
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return new ServiceResult<>(false, "Product price must be greater than zero", null, null);
        }
        if (request.getCategoryId() == null) {
            return new ServiceResult<>(false, "Category ID is required", null, null);
        }

        Optional<Product> existingProduct = productRepository.findByProductCode(request.getProductCode());
        if (existingProduct.isPresent()) {
            return new ServiceResult<>(false, "Product with this code already exists", null, null);
        }
        Optional<ProductCategory> existingProductCategory = productCategoryRepository.findByCategoryIdAndIsDeletedFalse(request.getCategoryId());
        if (existingProductCategory.isEmpty()) {
            return new ServiceResult<>(false, "Product category not exists", null, null);
        }

        String imageUrl;
        try {
            imageUrl = cloudinaryService.getImageUrlAfterUpload(request.getImageFile());
        } catch (Exception e) {
            return new ServiceResult<>(false, "Failed to upload image: " + e.getMessage(), null, null);
        }

        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                return new ServiceResult<>(false, "End date cannot be before start date", null, null);
            }
        }

        Product product = new Product();
        product.setProductCode(request.getProductCode().trim());
        product.setProductName(request.getProductName().trim());
        product.setProductType(request.getProductType());
        product.setUomDefault(request.getUomDefault());
        product.setPrice(request.getPrice());
        product.setBrand(request.getBrand());
        product.setImageSource(imageUrl);
        product.setSpecification(request.getSpecification());
        product.setStartDate(request.getStartDate());
        product.setEndDate(request.getEndDate());
        product.setIsCurrent(request.getIsCurrent());
        product.setCategoryId(request.getCategoryId());

        productRepository.save(product);

        return ServiceResult.success(product, "Save product successfully");
    }

    @Override
    public ServiceResult<Product> updateProduct(Long id, ProductRequest request) throws IOException{
        if (request == null) {
            return new ServiceResult<>(false, "Product request cannot be null", null, null);
        }
        if (request.getImageFile() == null || request.getImageFile().isEmpty()) {
            return new ServiceResult<>(false, "Image file cannot be empty", null, null);
        }
        if(id == null) {
            return new ServiceResult<>(false, "Product id is required", null, null);
        }
        if (request.getProductCode() == null || request.getProductCode().trim().isEmpty()) {
            return new ServiceResult<>(false, "Product code is required", null, null);
        }
        if (request.getProductName() == null || request.getProductName().trim().isEmpty()) {
            return new ServiceResult<>(false, "Product name is required", null, null);
        }
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return new ServiceResult<>(false, "Product price must be greater than zero", null, null);
        }
        if (request.getCategoryId() == null) {
            return new ServiceResult<>(false, "Category ID is required", null, null);
        }

        Product product = productRepository.findByProductId(id).orElse(null);
        if (product == null) {
            return new ServiceResult<>(false, "Product not exists", null, null);
        }
        Optional<Product> existingProductCode = productRepository.findByProductCode(request.getProductCode());
        if (existingProductCode.isPresent()) {
            return new ServiceResult<>(false, "Product with this code already exists", null, null);
        }
        Optional<ProductCategory> existingProductCategory = productCategoryRepository.findByCategoryIdAndIsDeletedFalse(request.getCategoryId());
        if (existingProductCategory.isEmpty()) {
            return new ServiceResult<>(false, "Product category not exists", null, null);
        }
        String imageUrl;
        try {
            imageUrl = cloudinaryService.getImageUrlAfterUpload(request.getImageFile());
        } catch (Exception e) {
            return new ServiceResult<>(false, "Failed to upload image: " + e.getMessage(), null, null);
        }

        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                return new ServiceResult<>(false, "End date cannot be before start date", null, null);
            }
        }

        product.setProductCode(request.getProductCode().trim());
        product.setProductName(request.getProductName().trim());
        product.setProductType(request.getProductType());
        product.setUomDefault(request.getUomDefault());
        product.setPrice(request.getPrice());
        product.setBrand(request.getBrand());
        product.setImageSource(imageUrl);
        product.setSpecification(request.getSpecification());
        product.setStartDate(request.getStartDate());
        product.setEndDate(request.getEndDate());
        product.setIsCurrent(request.getIsCurrent());
        product.setCategoryId(request.getCategoryId());

        productRepository.save(product);

        return ServiceResult.success(product, "Save product successfully");
    }

    @Override
    public ServiceResult<Void> deleteProduct(Long id){
        Product product = productRepository.findByProductIdAndIsDeletedFalse(id).orElse(null);
        if (product == null) {
            return new ServiceResult<>(false, "Product not exists", null, null);
        }
        product.setIsDeleted(true);
        productRepository.save(product);
        return ServiceResult.deleteSuccess("Delete product successfully");
    }

    @Override
    public ServiceResult<Page<Product>> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Product> products = productRepository.findByIsDeletedFalse(pageable);
        products.getContent().forEach(product -> {
            if (product.getCategoryId() != null) {
                Optional<ProductCategory> categoryOpt = productCategoryRepository.findById(product.getCategoryId());
                if (categoryOpt.isPresent()) {
                    product.setCategoryName(categoryOpt.get().getCategoryName());
                } else {
                    product.setCategoryName("N/A");
                }
            }
        });
        return ServiceResult.success(products, "Lấy danh sách sản phẩm thành công");
    }

    @Override
    @Transactional
    public ServiceResult<List<Product>> updateQuantityProduct(
            Map<String, Integer> realQuantityProduct) {

        List<Product> listSave = new ArrayList<>();
        Long branchId = generalService.getCurrentUser().getBranchId();

        for (Map.Entry<String, Integer> entry : realQuantityProduct.entrySet()) {

            String productCode = entry.getKey();
            Integer realQuantity = entry.getValue();

            if (realQuantity == null || realQuantity < 0) {
                continue;
            }

            List<Product> products =
                    productRepository
                            .findAllByIsDeletedIsFalseAndStatusAndBranchIdAndProductCodeAndQuantityGreaterThanOrderByProductIdAsc(
                                    ProductStatus.APPROVED.toString(),
                                    branchId,
                                    productCode,
                                    0
                            );

            if (products.isEmpty()) {
                continue;
            }

            // Tổng tồn hiện tại
            int totalCurrent = products.stream()
                    .mapToInt(Product::getQuantity)
                    .sum();

            if (totalCurrent < realQuantity) {
                throw new BadRequestException(
                        "Real quantity greater than current stock for productCode: " + productCode
                );
            }

            // Phân bổ lại từ cuối → đầu
            int remain = realQuantity;

            for (int i = products.size() - 1; i >= 0; i--) {
                Product product = products.get(i);
                int currentQty = product.getQuantity();

                if (remain <= 0) {
                    product.setQuantity(0);
                } else if (currentQty <= remain) {
                    product.setQuantity(currentQty);
                    remain -= currentQty;
                } else {
                    product.setQuantity(remain);
                    remain = 0;
                }

                listSave.add(product);
            }
        }

        productRepository.saveAll(listSave);
        return ServiceResult.success(listSave, "update product successfully");
    }

}
