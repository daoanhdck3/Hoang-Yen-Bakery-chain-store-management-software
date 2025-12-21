package com.example.hoangyenbakery.matrix.production;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.enums.PlanStatus;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component("PRODUCTION_SUCCESS")
@AllArgsConstructor
public class ProductionSuccess implements ApprovalActionHandler {

    private final GeneralMatrixService generalMatrixService;
    private final ApplicationsRepository applicationsRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionPlanDetailRepository productionPlanDetailRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;
    private final PreOrderRepository  preOrderRepository;

    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
        ProductionPlan plan = productionPlanRepository.findByPlanId(applications.getEntityId())
                .orElseThrow(() -> new NotFound("Not found production plan"));

        plan.setStatus(PlanStatus.COMPLETE.toString());
        productionPlanRepository.save(plan);

        List<ProductionPlanDetail> planDetailList = productionPlanDetailRepository.findByPlanId(plan.getPlanId());
        Set<Long> preorderDetailId = planDetailList.stream()
                .map(ProductionPlanDetail::getPreorderId)
                .collect(Collectors.toSet());

        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllByPreorderIdIn(preorderDetailId);
        List<PreOrderDetail> listSave = new ArrayList<>();
        for (PreOrderDetail preOrderDetail : preOrderDetailList) {
            preOrderDetail.setStatus(PreOrderStatus.PRODUCTION_SUCCESS.toString());

            listSave.add(preOrderDetail);
        }
        preOrderDetailRepository.saveAll(listSave);

        Set<Long> preorderIds = preOrderDetailList.stream()
                .map(p -> p.getPreorderId())
                .collect(Collectors.toSet());

        List<PreOrder> preOrders = preOrderRepository.findAllById(preorderIds);

        // Update status cho PreOrder
        for (PreOrder preOrder : preOrders) {
            preOrder.setStatus(PreOrderStatus.PRODUCTION_SUCCESS.toString());
        }

        preOrderRepository.saveAll(preOrders);
    }

    @Override
    public void onRejected(Long recordId) {

    }
}
