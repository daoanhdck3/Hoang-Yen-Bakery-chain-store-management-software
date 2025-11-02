package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.ProductionPlanDetail;
import com.example.hoangyenbakery.entity.dto.request.productionplan.PlanDetailReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ProductionPlanDetailService {
    ServiceResult<List<ProductionPlanDetail>> createListProductionPlanDetail(Long productionPlanId,List<PlanDetailReq> planDetailReqs);
}
