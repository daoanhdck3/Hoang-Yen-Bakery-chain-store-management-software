package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.ProductCode;
import com.example.hoangyenbakery.entity.dto.request.CreateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.request.UpdateProductCodeReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.ProductCodeService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product-code")
@AllArgsConstructor
public class ProductCodeController {

    private final ProductCodeService productCodeService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductCode>>> getAllProductCodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<ProductCode>> result = productCodeService.findAllProductCodes(page, size);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductCode>> getProductCodeById(@PathVariable Long id) {
        ServiceResult<ProductCode> result = productCodeService.findByProductCodeId(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/code/{productCode}")
    public ResponseEntity<ApiResponse<ProductCode>> getProductCodeByCode(@PathVariable String productCode) {
        ServiceResult<ProductCode> result = productCodeService.findByProductCode(productCode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/name/{productName}")
    public ResponseEntity<ApiResponse<List<ProductCode>>> getProductCodeByProductName(@PathVariable String productName) {
        ServiceResult<List<ProductCode>> result = productCodeService.findByProductName(productName);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductCode>> createProductCode(@RequestBody CreateProductCodeReq productCode) {
        ServiceResult<ProductCode> result = productCodeService.createProductCode(productCode);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(result.getData(), result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductCode>> updateProductCode(
            @PathVariable Long id,
            @RequestBody UpdateProductCodeReq productCode) {
        ServiceResult<ProductCode> result = productCodeService.updateProductCode(id, productCode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteProductCode(@PathVariable Long id) {
        ServiceResult<String> result = productCodeService.deleteProductCode(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
