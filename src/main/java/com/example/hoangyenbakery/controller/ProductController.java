package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.product.CreateProductBranchRequest;
import com.example.hoangyenbakery.entity.dto.request.product.ProductRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.CloudinaryService;
import com.example.hoangyenbakery.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final CloudinaryService cloudinaryService;

    @PostMapping("/save-image")
    public ResponseEntity<ApiResponse<?>> testSaveImage(
            @RequestParam("file") MultipartFile imageFile) throws IOException {

        String result = cloudinaryService.getImageUrlAfterUpload(imageFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Save success image"));
    }

    @PostMapping()
    public ResponseEntity<ApiResponse<?>> addProduct(
            @RequestBody ProductRequest productRequest) throws IOException {

        ServiceResult<Product> result = productService.addProduct(productRequest);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }
    @PostMapping("/add-to-branch")
    public ResponseEntity<ApiResponse<?>> addProduct(
            @RequestBody CreateProductBranchRequest request) throws IOException {

        ServiceResult<List<Product>> result = productService.addProductToBranch(request);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest productRequest) throws IOException {

        ServiceResult<Product> result = productService.updateProduct(id, productRequest);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateProduct(@PathVariable Long id){
        ServiceResult<Void> result = productService.deleteProduct(id);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }else return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ServiceResult<Page<Product>> result = productService.getAllProducts(page, size);

        if (result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getProductById(@PathVariable Long id) {
        ServiceResult<Product> result = productService.getProductById(id);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND) // Hoặc BAD_REQUEST
                    .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
        }
    }

    @PutMapping("/update-quantity")
    public ResponseEntity<ApiResponse<List<Product>>> updateProductQuantity(@RequestBody Map<String, Integer> realQuantityProduct) {
        ServiceResult<List<Product>> result = productService.updateQuantityProduct(realQuantityProduct);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail(HttpStatus.NOT_FOUND, result.getMessage()));
        }
    }
}

