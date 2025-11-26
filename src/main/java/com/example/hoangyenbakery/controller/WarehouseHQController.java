package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromPlan;
import com.example.hoangyenbakery.entity.dto.request.RequestSendProduct;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.WareHouseHQService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/warehouse-hq")
@AllArgsConstructor
public class WarehouseHQController {

    private final WareHouseHQService wareHouseHQService;

    @PostMapping("/import-product")
    public ResponseEntity<ApiResponse<Applications>> getProductFromProduction(@RequestBody ImportProductFromPlan importProductFromPlan) {
        ServiceResult<Applications> result = wareHouseHQService.getProductFromProduction(importProductFromPlan);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @PostMapping("/export-product/{branchId}")
    public ResponseEntity<ApiResponse<Applications>> exportProductToBranch(@PathVariable Long branchId,@RequestBody RequestSendProduct requestSendProduct) {
        ServiceResult<Applications> result = wareHouseHQService.requestSendProduct(branchId,requestSendProduct);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

}
