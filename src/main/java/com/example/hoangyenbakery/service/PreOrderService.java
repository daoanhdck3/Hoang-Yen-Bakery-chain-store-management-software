package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.PreOrder;
import com.example.hoangyenbakery.entity.PreOrderDetail;
import com.example.hoangyenbakery.entity.dto.request.PaymentPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.entity.dto.response.PlanDetailRes;
import com.example.hoangyenbakery.entity.dto.response.PreOrderSendCountShift;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public interface PreOrderService {
    ServiceResult<Page<PreOrderResponse>> getAllPreOrders(int page, int size);
    ServiceResult<PreOrder> getPreOrderById(Long preOrderId);
    ServiceResult<PreOrder> createNewPreOrder(PreOrderReq preOrderReq);
    ServiceResult<PreOrder> updatePreOrder(Long preOrderId, PreOrder preOrder);
    ServiceResult<PreOrder> deletePreOrder(Long preOrderId);
    ServiceResult<Page<PreOrderResponse>> getAllPreOrdersByBranchId( int page, int size);
    ServiceResult<Page<PlanDetailRes>> getAllPreOrderDetails(LocalDate shipDate, ProductionShift shift, int page, int size);
    ServiceResult<List<PreOrderSendCountShift>> getAllPreOrderDetailsByBranch();
    ServiceResult<List<PreOrderDetail>> getPreorderDetailByIds(List<Long> ids);
    ServiceResult<List<PreOrderDetail>> getPreorderDetailByPreOrderId(Long preOrderId);
    ServiceResult<PreOrder> paymentProcess(Long preOrderId, PaymentPreOrderReq paymentPreOrderReq);
    ServiceResult<Page<PreOrder>> searchByDeliverDate(LocalDate deliveryDate, int page, int size);
    ServiceResult<PreOrder> payOfflineDeposit(Long preOrderId);
}
