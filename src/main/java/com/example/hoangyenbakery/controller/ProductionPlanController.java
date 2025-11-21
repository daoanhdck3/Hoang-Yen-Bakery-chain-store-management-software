package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.ProductionPlanDetail;
import com.example.hoangyenbakery.entity.dto.request.CreateProductionPlanReq;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.ProductionPlanDetailService;
import com.example.hoangyenbakery.service.ProductionPlanService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/production-plan")
@AllArgsConstructor
public class ProductionPlanController {

    private final ProductionPlanService productionPlanService;
    private final ProductionPlanDetailService productionPlanDetailService;

    @GetMapping()
    public ResponseEntity<ApiResponse<Page<ProductionPlan>>> getAll(@RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "10") int size){
        ServiceResult<Page<ProductionPlan>> result = productionPlanService.getAllProductionPlan(page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("{planId}")
    public ResponseEntity<ApiResponse<Page<ProductionPlanDetail>>> viewDetail(@PathVariable("planId") Long planId,
                                                                              @RequestParam(defaultValue = "0") int page,
                                                                              @RequestParam(defaultValue = "10") int size){
        ServiceResult<Page<ProductionPlanDetail>> result = productionPlanDetailService.viewDetailProductionPlan(planId, page, size);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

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

    @PostMapping("/success")
    public ResponseEntity<ApiResponse<Applications>> success(@RequestBody ProcessPlanSuccessReq processPlanSuccessReq) {
        ServiceResult<Applications> result = productionPlanService.productionSuccess(processPlanSuccessReq);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

}
