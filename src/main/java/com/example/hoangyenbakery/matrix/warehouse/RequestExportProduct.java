package com.example.hoangyenbakery.matrix.warehouse;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.ProductSend;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.repository.ProductSendRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component("REQUEST_EXPORT_PRODUCT")
@AllArgsConstructor
public class RequestExportProduct implements ApprovalActionHandler {

    private final GeneralMatrixService generalMatrixService;
    private final ProductSendRepository productSendRepository;
    private final ProductRepository productRepository;

    @Override
    public void onApproved(Long recordId) {
//        Applications applications = generalMatrixService.getApplication(recordId);
//
//        ProductSend productSend = productSendRepository.findById(applications.getEntityId())
//                .orElseThrow(() -> new NotFound("product not found"));
//
//        List<Product> listProductSend = productRepository.findAllByProductSend(productSend.getSendId());
//
//        List<Product> listSave = new ArrayList<>();
//        for (Product product : listProductSend) {
//            product.setStatus(ProductStatus.APPROVED.toString());
//
//            listSave.add(product);
//        }
//        productRepository.saveAll(listSave);
    }

    @Override
    public void onRejected(Long recordId) {

    }
}
