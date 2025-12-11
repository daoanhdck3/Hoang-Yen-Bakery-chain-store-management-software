package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.ProductCategory;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.product.ProductResponse;
import com.example.hoangyenbakery.service.ProductCategoryService;
import com.example.hoangyenbakery.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/pos")
@RequiredArgsConstructor
public class PosController {

    private final ProductService productService;
    private final ProductCategoryService productCategoryService;

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByBranch(
            @RequestParam(value = "productCode", required = false) String productCode,
            @RequestParam(value = "productName", required = false) String productName,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "branchId", required = false) Long branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<ProductResponse>> result = productService.getProductByBranch(
                productCode,
                productName,
                categoryId,
                branchId,
                page,
                size);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
    }

    @GetMapping("/product-category")
    public ResponseEntity<ApiResponse<Page<ProductCategory>>> getProductCategory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<ProductCategory>> result = productCategoryService.getAllProductCategoryInBranch(page,size);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
    }
}
