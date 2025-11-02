package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.ProductionPlanDetail;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.service.ProductionPlanDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/production-detail")
public class ProductionPlanDetailController {

    @Autowired
    private ProductionPlanDetailService productionPlanDetailService;

    @PostMapping("/{planId}")
    public ResponseEntity<ApiResponse<List<ProductionPlanDetail>>> createProductionPlanDetail(@PathVariable Long planId, @RequestBody List<PlanDetailReq> planDetailReq){
        ServiceResult<List<ProductionPlanDetail>> result = productionPlanDetailService.createListProductionPlanDetail(planId,planDetailReq);

        return ResponseEntity.ok(ApiResponse.success(result.getData(),result.getMessage()));
    }
}
