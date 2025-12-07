package com.example.hoangyenbakery.matrix.warehouse;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.ApprovalActionHandler;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.PreOrderDetailRepository;
import com.example.hoangyenbakery.repository.PreOrderRepository;
import com.example.hoangyenbakery.repository.ProductRepository;
import com.example.hoangyenbakery.repository.ProductSendRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component("REQUEST_EXPORT_PRODUCT")
@AllArgsConstructor
public class RequestExportProduct implements ApprovalActionHandler {

    private final GeneralMatrixService generalMatrixService;
    private final ProductSendRepository productSendRepository;
    private final ProductRepository productRepository;
    private final PreOrderRepository preOrderRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;

    /**
     * lấy preorder detail từ product sau đó chuyển thành pending ready đang vận chuyển
     * */
    @Override
    public void onApproved(Long recordId) {
        Applications applications = generalMatrixService.getApplication(recordId);

        ProductSend productSend = productSendRepository.findById(applications.getEntityId())
                .orElseThrow(() -> new NotFound("product not found"));

        List<Product> listProductSend = productRepository.findAllByProductSend(productSend.getSendId());

        List<Long> preOrderDetailId = listProductSend.stream()
                .map(Product::getPreOrderDetailId)
                .collect(Collectors.toList());

        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllById(preOrderDetailId);

        for (PreOrderDetail preOrderDetail1 : preOrderDetailList) {
            preOrderDetail1.setStatus(PreOrderStatus.PENDING_READY.toString());
        }

        preOrderDetailRepository.saveAll(preOrderDetailList);

        Set<Long> preorderIds = preOrderDetailList.stream()
                .map(p -> p.getPreorderId())
                .collect(Collectors.toSet());

        List<PreOrder> preOrders = preOrderRepository.findAllById(preorderIds);

        // Update status cho PreOrder
        for (PreOrder preOrder : preOrders) {
            preOrder.setStatus(PreOrderStatus.PENDING_READY.toString());
        }

        preOrderRepository.saveAll(preOrders);
    }

    @Override
    public void onRejected(Long recordId) {

    }
}
