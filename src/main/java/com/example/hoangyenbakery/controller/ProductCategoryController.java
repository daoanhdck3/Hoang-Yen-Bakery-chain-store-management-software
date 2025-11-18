package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.ProductCategory;
import com.example.hoangyenbakery.entity.dto.request.product.ProductCategoryRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.ProductCategoryService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product-category")
@AllArgsConstructor

public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    @PostMapping()
    public ResponseEntity<ApiResponse<?>> addProductCategory(
            @RequestBody ProductCategoryRequest request){

        ServiceResult<ProductCategory> result = productCategoryService.addProductCategory(request);
        if(!result.isSuccess()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateProductCategory(
            @PathVariable Long id,
            @RequestBody ProductCategoryRequest request){

        ServiceResult<ProductCategory> result = productCategoryService.updateProductCategory(id, request);
        if(!result.isSuccess()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteProductCategory(@PathVariable Long id){
        ServiceResult<Void> result = productCategoryService.deleteProductCategory(id);
        if(!result.isSuccess()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        ServiceResult<Page<ProductCategory>> result = productCategoryService.getAllProductCategory(page, size);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getCategoryById(@PathVariable Long id) {
        ServiceResult<ProductCategory> result = productCategoryService.getProductCategoryById(id);

        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
        }

        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
