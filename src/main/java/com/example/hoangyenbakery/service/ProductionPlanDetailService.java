package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductionPlanDetail;
import com.example.hoangyenbakery.entity.dto.request.ProcessPlanSuccessReq;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductionPlanDetailService {
    ServiceResult<List<ProductionPlanDetail>> createListProductionPlanDetail(Long productionPlanId,List<PlanDetailReq> planDetailReqs);
    ServiceResult<Page<ProductionPlanDetail>> viewDetailProductionPlan(Long planId, int page, int size);

    ServiceResult<List<ProductionPlanDetail>> proccessSuccess(ProcessPlanSuccessReq  processPlanSuccessReq);
}
