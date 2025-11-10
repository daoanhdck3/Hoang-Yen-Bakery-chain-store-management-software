package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.dto.request.CreateProductionPlanReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.ProductionPlanService;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/production-plan")
@AllArgsConstructor
public class ProductionPlanController {

    private final ProductionPlanService productionPlanService;

    @PostMapping()
    public ResponseEntity<ApiResponse<ProductionPlan>> createProductionPlan(@RequestBody CreateProductionPlanReq productionPlan) {
        ServiceResult<ProductionPlan> result = productionPlanService.createProductionPlan(productionPlan);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/print/{planId}")
    public ResponseEntity<byte[]> print(@PathVariable Long planId) {
        ServiceResult<PdfFileDto> result = productionPlanService.printPlan(planId);

        if (result.getData() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename(result.getData().getFileName()).build());

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(result.getData().getData());
    }

    @PostMapping("/send-application/{planId}")
    public ResponseEntity<ApiResponse<ProductionPlan>> sendApplication(@PathVariable Long planId) {
        ServiceResult<ProductionPlan> result = productionPlanService.createApplicationToManager(planId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }


}
