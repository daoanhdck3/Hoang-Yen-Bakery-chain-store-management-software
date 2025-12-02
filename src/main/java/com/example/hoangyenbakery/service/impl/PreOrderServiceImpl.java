package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.preorder.ListProductPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.entity.dto.response.PlanDetailRes;
import com.example.hoangyenbakery.entity.dto.response.PreOrderSendCountShift;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.PreOrderDetailStatus;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.PreOrderService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PreOrderServiceImpl implements PreOrderService {

    private final PreOrderRepository preOrderRepository;
    private final GeneralService generalService;
    private final EmployeeRepository employeeRepository;
    private final CustomerService customerService;
    private final ProductRepository productRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;
//    private final ProductionPlanService productionPlanService;
//    private final ProductionPlanDetailRepository productionPlanDetailRepository;
    private final RecipeRepository recipeRepository;
    private final ProductCodeRepository productCodeRepository;
    private final BranchRepository branchRepository;

    @Override
    public ServiceResult<Page<PreOrder>> getAllPreOrders(int page,int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PreOrder> preOrderPage = preOrderRepository.findAllByIsDeletedIsFalse(pageable);

        return ServiceResult.success(preOrderPage,"Get All Pre Order by branch Success");
    }

    @Override
    public ServiceResult<Page<PreOrder>> getAllPreOrdersByBranchId(int page, int size) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Pageable pageable = PageRequest.of(page, size);
        Page<PreOrder> preOrderPage = preOrderRepository.findAllByIsDeletedIsFalseAndBranchId(pageable,employee.getBranchId());

        return ServiceResult.success(preOrderPage,"Get All Pre Order by branch Success");
    }

    @Override
    public ServiceResult<PreOrder> getPreOrderById(Long preOrderId) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndIsDeletedIsFalse(preOrderId, employee.getBranchId())
                .orElseThrow(()->new NotFound("PreOrder Not Found"));
        return ServiceResult.success(preOrder,"Get Pre Order by branch Success");
    }

    //1. tạo đơn preorder
    //2. tạo kế hoạch sản xuất
    //3. tạo preorder detail và plan detail
    //4. tạo bản yêu cầu nguyên liệu sản xuất
    @Transactional
    @Override
    public ServiceResult<PreOrder> createNewPreOrder(PreOrderReq preOrderReq) {
        ServiceResult<Customer> customer = customerService.getCustomerByPhone(preOrderReq.getShipPhone());

        //tạo đơn pre-order
        PreOrder preOrder = PreOrder.builder()
                .preorderNumber(generalService.generateNextPreOrderNumber())
                .customerId(customer.getData() != null ? customer.getData().getCustomerId() :  null)
                .branchId(generalService.getCurrentUser().getBranchId())
                .deliveryDate(preOrderReq.getShipDate())
                .deliveryTime(preOrderReq.getShipTime())
                .note(preOrderReq.getNote())
                .preorderId(null)
                .createdAt(LocalDateTime.now())
                .depositAmount(preOrderReq.getDepositAmount())
                .depositStatus(PreOrderStatus.NOT_PAID.toString())
                .isDeleted(false)
                .build();

        preOrderRepository.save(preOrder);

        List<String> productCodes = preOrderReq.getListProductPreOrderReq()
                .stream()
                .map(ListProductPreOrderReq::getProductCode)
                .toList();

        Map<String, ProductCode> productMap = productCodeRepository
                .findByIsDeletedIsFalseAndProductCodeIn(productCodes)
                .stream()
                .collect(Collectors.toMap(ProductCode::getProductCode, p -> p));
        Map<String, Recipe> recipeMap = recipeRepository
                .findByIsDeletedFalseAndProductCodeIn(productCodes)
                .stream()
                .collect(Collectors.toMap(Recipe::getProductCode, p -> p));

        //tạo pre-order chi tiết và plan chi tiết
        List<PreOrderDetail> preOrderDetails = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (ListProductPreOrderReq i :  preOrderReq.getListProductPreOrderReq()) {
            BigDecimal quantity = BigDecimal.valueOf(i.getQuantity());
            BigDecimal unitPrice = productMap.get(i.getProductCode()).getPrice();
            PreOrderDetail preOrderDetail = PreOrderDetail.builder()
                    .preorderId(preOrder.getPreorderId())
                    .quantity(i.getQuantity())
                    .unitPrice(unitPrice)
                    .note(i.getNote())
                    .createdAt(preOrder.getCreatedAt())
                    .isDeleted(false)
                    .status(PreOrderDetailStatus.APPROVED.toString())
                    .productCode(i.getProductCode())
                    .branchId(preOrder.getBranchId())
                    .subtotal(unitPrice.multiply(quantity))
                    .build();

            totalPrice = totalPrice.add(unitPrice.multiply(quantity));
            preOrderDetails.add(preOrderDetail);
        }
        preOrderDetailRepository.saveAll(preOrderDetails);

        preOrder.setTotalAmount(totalPrice);
        preOrderRepository.save(preOrder);

        return ServiceResult.success(preOrder,"Create New PreOrder Success");
    }

    @Override
    public ServiceResult<PreOrder> updatePreOrder(Long preOrderId, PreOrder preOrder) {
        return null;
    }

    @Override
    public ServiceResult<PreOrder> deletePreOrder(Long preOrderId) {
        return null;
    }

    @Override
    public ServiceResult<Page<PlanDetailRes>> getAllPreOrderDetails(LocalDate shipDate, ProductionShift shift, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        LocalTime shipTimeAt;
        LocalTime shipTimeEnd;
        if (ProductionShift.AM.equals(shift)) {
            shipTimeAt = LocalTime.of(11,30); //11h30 trưa
            shipTimeEnd = LocalTime.of(17,30);//5h chiều
        }else {
            shipTimeAt = LocalTime.of(7,30);
            shipTimeEnd = LocalTime.of(11,30);

            shipDate = shipDate.plusDays(1);
        }

        Page<PlanDetailRes> result = preOrderDetailRepository.findPlanDetailsByStatusAndCreatedAtBetween(PreOrderDetailStatus.APPROVED.toString(),shipTimeAt,shipTimeEnd,shipDate,pageable);
        return ServiceResult.success(result,"Get All Pre Order Details");
    }

    @Override
    public ServiceResult<List<PreOrderSendCountShift>> getAllPreOrderDetailsByBranch() {
        List<PreOrderSendCountShift> result = preOrderDetailRepository.getPreorderSendNative().stream()
                .map(r -> {
                    // r[6] là array Long[]
                    List<Long> detailIds = r[6] != null
                            ? Arrays.asList((Long[]) r[6])
                            : Collections.emptyList();

                    return new PreOrderSendCountShift(
                            (String) r[0],                                  // branchName
                            ((java.sql.Date) r[1]).toLocalDate(),           // createdDate
                            (String) r[2],                                  // shift
                            ((Number) r[3]).intValue(),                     // totalOrders
                            ((Number) r[4]).intValue(),                     // totalQuantity
                            (BigDecimal) r[5],                              // totalAmount
                            detailIds                                       // preorderDetailIds
                    );
                })
                .collect(Collectors.toList());

        return ServiceResult.success(result, "Get All Pre Order Details");
    }

    @Override
    public ServiceResult<List<PreOrderDetail>> getPreorderDetailByIds(List<Long> ids) {
        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllByPreorderDetailIdIn(ids);
        return ServiceResult.success(preOrderDetailList,"Get All Pre Order Details");
    }

    @Override
    public ServiceResult<List<PreOrderDetail>> getPreorderDetailByPreOrderId(Long preOrderId) {
        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllByPreorderId(preOrderId);
        return ServiceResult.success(preOrderDetailList,"Get All Pre Order Details");
    }

}
