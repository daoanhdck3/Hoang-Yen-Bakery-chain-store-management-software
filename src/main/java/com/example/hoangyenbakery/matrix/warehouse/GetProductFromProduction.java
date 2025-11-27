package com.example.hoangyenbakery.matrix.warehouse;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.ProductionBatch;
import com.example.hoangyenbakery.entity.ProductionPlan;
import com.example.hoangyenbakery.entity.enums.PlanStatus;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.repository.ProductionBatchRepository;
import com.example.hoangyenbakery.repository.ProductionPlanRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component("IMPORT_PRODUCT_FROM_PLAN")
@AllArgsConstructor
public class GetProductFromProduction implements ApprovalActionHandler {

    private final ProductionBatchRepository productionBatchRepository;
    private final ProductRepository productRepository;
    private final GeneralMatrixService generalMatrixService;
    private final ProductionPlanRepository productionPlanRepository;

    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
        ProductionBatch productionBatch = productionBatchRepository.findById(applications.getEntityId())
                .orElseThrow(() -> new NotFound("productionBatch not found"));

        ProductionPlan plan = productionPlanRepository.findByPlanId(productionBatch.getPlanId())
                .orElseThrow(() -> new NotFound("productionPlan not found"));
        plan.setStatus(PlanStatus.IMPORT.toString());
        productionPlanRepository.save(plan);

        List<Product> productList = productRepository
                .findByIsDeletedIsFalseAndBranchIdAndStatusAndProductionBatch(1L,
                        ProductStatus.PENDING.toString(),productionBatch.getBatchId());

        List<Product> listSave = new ArrayList<>();
        for (Product product : productList) {
            product.setStatus(ProductStatus.APPROVED.toString());

            listSave.add(productRepository.save(product));
        }
        productRepository.saveAll(listSave);
    }

    @Override
    public void onRejected(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);
        ProductionBatch productionBatch = productionBatchRepository.findById(applications.getEntityId())
                .orElseThrow(() -> new NotFound("productionBatch not found"));

        List<Product> productList = productRepository
                .findByIsDeletedIsFalseAndBranchIdAndStatusAndProductionBatch(1L,
                        ProductStatus.PENDING.toString(),productionBatch.getBatchId());

        List<Product> listSave = new ArrayList<>();
        for (Product product : productList) {
            product.setStatus(ProductStatus.REJECTED.toString());

            listSave.add(productRepository.save(product));
        }
        productRepository.saveAll(listSave);
    }
}
