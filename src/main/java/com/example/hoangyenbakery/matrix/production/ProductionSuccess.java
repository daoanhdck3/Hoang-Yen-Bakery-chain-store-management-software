package com.example.hoangyenbakery.matrix.production;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.enums.PlanStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.ApplicationsRepository;
import com.example.hoangyenbakery.repository.ProductionPlanRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component("PRODUCTION_SUCCESS")
@AllArgsConstructor
public class ProductionSuccess implements ApprovalActionHandler {

    private final GeneralMatrixService generalMatrixService;
    private final ApplicationsRepository applicationsRepository;
    private final ProductionPlanRepository productionPlanRepository;

    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
        ProductionPlan plan = productionPlanRepository.findByPlanId(applications.getPlanId())
                .orElseThrow(() -> new NotFound("Not found production plan"));

        plan.setStatus(PlanStatus.COMPLETE.toString());
        productionPlanRepository.save(plan);
    }

    @Override
    public void onRejected(Long recordId) {

    }
}
