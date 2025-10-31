package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.product.ProductRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.CloudinaryService;
import com.example.hoangyenbakery.service.ProductCategoryService;
import com.example.hoangyenbakery.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final ProductCategoryService productCategoryService;
    private final CloudinaryService cloudinaryService;

    @PostMapping("/save-image")
    public ResponseEntity<ApiResponse<?>> testSaveImage(
            @RequestParam("file") MultipartFile imageFile) throws IOException {

        String result = cloudinaryService.getImageUrlAfterUpload(imageFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Save success image"));
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> addProduct(
            @RequestPart("product") ProductRequest productRequest,
            @RequestParam("file") MultipartFile imageFile) throws IOException {

        ServiceResult<Product> result = productService.addProduct(productRequest, imageFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

}
