package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromHQ;
import com.example.hoangyenbakery.entity.dto.request.warehouse.WarehouseRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.WareHouseHQService;
import com.example.hoangyenbakery.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final WareHouseHQService wareHouseHQService;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addProductToWarehouse(
            @RequestBody List<WarehouseRequest> warehouseRequests) {

        ServiceResult<?> result = warehouseService.addProductsToWarehouse(warehouseRequests);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
    }

    @PutMapping
    public ResponseEntity<ApiResponse<?>> updateWarehouse(@RequestBody WarehouseRequest request) {
        ServiceResult<?> result = warehouseService.updateWarehouse(request);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
    }

    @GetMapping("/send/{sendId}")
    public ResponseEntity<ApiResponse<?>> sendWarehouse(@PathVariable Long sendId) {
        ServiceResult<List<Product>> result = wareHouseHQService.getProductSend(sendId);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<Applications>> importProduct(@RequestBody ImportProductFromHQ importProductFromHQ) {
        ServiceResult<Applications> result = warehouseService.importProducts(importProductFromHQ);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        } else {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
        }
    }
}
