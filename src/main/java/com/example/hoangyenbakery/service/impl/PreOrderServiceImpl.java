package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.PaymentPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.ListProductPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.entity.dto.response.PlanDetailRes;
import com.example.hoangyenbakery.entity.dto.response.PreOrderSendCountShift;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse;
import com.example.hoangyenbakery.entity.enums.*;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.PreOrderService;
import com.example.hoangyenbakery.service.WarehouseService;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.example.hoangyenbakery.entity.enums.DepositStatus.CASH_PAID;
import static com.example.hoangyenbakery.entity.enums.OrderStatus.DONE;
import static com.example.hoangyenbakery.entity.enums.PaymenMethod.CASH;
import static com.example.hoangyenbakery.entity.enums.PreOrderStatus.*;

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

    private final WarehouseService warehouseService;

    @Override
    public ServiceResult<Page<PreOrderResponse>> getAllPreOrders(int page,int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PreOrderResponse> preOrderPage = preOrderRepository.findAllByIsDeletedIsFalse(pageable);

        return ServiceResult.success(preOrderPage,"Get All Pre Order by branch Success");
    }

    @Override
    public ServiceResult<Page<PreOrderResponse>> getAllPreOrdersByBranchId(int page, int size) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Pageable pageable = PageRequest.of(page, size);
        Page<PreOrderResponse> preOrderPage = preOrderRepository.findAllByIsDeletedIsFalseAndBranchId(pageable,employee.getBranchId());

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
                .shipPhone(preOrderReq.getShipPhone())
                .shipAddress(preOrderReq.getShipAddress())
                .note(preOrderReq.getNote())
                .preorderId(null)
                .createdAt(LocalDateTime.now())
                .depositAmount(preOrderReq.getDepositAmount())
                .status(NOT_PAID.toString())
                .depositStatus(NOT_PAID.toString())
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
            shipTimeAt = LocalTime.of(7,30);
            shipTimeEnd = LocalTime.of(11,30);
        }else {
            shipTimeAt = LocalTime.of(11,30); //11h30 trưa
            shipTimeEnd = LocalTime.of(17,30);//5h chiều
        }

        Page<PlanDetailRes> result = preOrderDetailRepository.findPlanDetailsByStatusAndCreatedAtBetween(PreOrderDetailStatus.APPROVED.toString(),shipTimeAt,shipTimeEnd,shipDate,pageable);
        return ServiceResult.success(result,"Get All Pre Order Details");
    }

    @Override
    public ServiceResult<List<PreOrderSendCountShift>> getAllPreOrderDetailsByBranch() {

        List<PreOrderSendCountShift> result =
                preOrderDetailRepository.getPreorderSendNative()
                        .stream()
                        .map(r -> {

                            // ---- DATE ----
                            LocalDate orderDate = null;
                            if (r[1] != null) {
                                orderDate = ((java.sql.Date) r[1]).toLocalDate();
                            }

                            // ---- ARRAY_AGG ----
                            List<Long> detailIds = Collections.emptyList();
                            if (r[7] != null) {
                                if (r[7] instanceof Long[]) {
                                    detailIds = Arrays.asList((Long[]) r[7]);
                                } else if (r[7] instanceof java.sql.Array) {
                                    try {
                                        Long[] arr = (Long[]) ((java.sql.Array) r[7]).getArray();
                                        detailIds = Arrays.asList(arr);
                                    } catch (SQLException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }

                            return new PreOrderSendCountShift(
                                    (String) r[0],                  // branchName
                                    orderDate,                      // deliveryDate
                                    (String) r[2],                  // shift
                                    (String) r[3],                  // orderStatus
                                    ((Number) r[4]).intValue(),     // totalOrders
                                    ((Number) r[5]).intValue(),     // totalQuantity
                                    (BigDecimal) r[6],              // totalAmount
                                    detailIds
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

    @Transactional
//    @Override
    public ServiceResult<PreOrder> paymentProcess(Long preOrderId, PaymentPreOrderReq paymentPreOrderReq) {

        PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndStatus(
                preOrderId,
                generalService.getCurrentUser().getBranchId(),
                NOT_PAID.toString()
        ).orElseThrow(() -> new NotFound("Không tìm thấy đơn hàng"));

        // Lấy danh sách detail trong PreOrder
        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllByPreorderId(preOrderId);

        // Lấy danh sách product code
        List<String> productCodes = preOrderDetailList.stream()
                .map(PreOrderDetail::getProductCode)
                .collect(Collectors.toList());

        // Gom số lượng order theo productCode
        Map<String, Integer> quantityOrderMap = preOrderDetailList.stream()
                .collect(Collectors.groupingBy(
                        PreOrderDetail::getProductCode,
                        Collectors.summingInt(PreOrderDetail::getQuantity)
                ));

        // Lấy danh sách product trong kho (nhiều dòng)
        List<Product> productListInBranch = productRepository
                .findAllByIsDeletedIsFalseAndBranchIdAndStatusAndProductCodeInAndQuantityGreaterThanOrderByCreatedDate(
                        generalService.getCurrentUser().getBranchId(),
                        ApprovalRequestStatus.APPROVED.toString(),
                        productCodes,0
                );

        // Gom theo productCode để FIFO theo từng sản phẩm
        Map<String, List<Product>> productInBranchMap =
                productListInBranch.stream()
                        .collect(Collectors.groupingBy(Product::getProductCode));

        List<Product> listSave = new ArrayList<>();

        for (String productCode : productCodes) {

            int quantityNeeded = quantityOrderMap.get(productCode);

            // Lấy tất cả lô hàng của product theo thứ tự createdDate ASC
            List<Product> lots = productInBranchMap.get(productCode);

            if (lots == null || lots.isEmpty()) {
                throw new BadRequestException("Không tìm thấy hàng trong kho cho sản phẩm " + productCode);
            }

            for (Product lot : lots) {

                if (quantityNeeded <= 0) break;

                int available = lot.getQuantity();

                if (available >= quantityNeeded) {
                    // Lô này đủ
                    lot.setQuantity(available - quantityNeeded);
                    quantityNeeded = 0;
                } else {
                    // Lô này không đủ → trừ hết, chuyển sang lô tiếp
                    lot.setQuantity(0);
                    quantityNeeded -= available;
                }

                listSave.add(lot);
            }

            if (quantityNeeded > 0) {
                throw new BadRequestException("Sản phẩm " + productCode + " không đủ số lượng trong kho");
            }
        }

        // Lưu lại số lượng sau khi trừ theo FIFO
        productRepository.saveAll(listSave);

        // Update PreOrder
        preOrder.setStatus(PAID.toString());
        preOrder.setPaidTime(LocalDateTime.now());
        preOrder.setPaymentMethod(paymentPreOrderReq.getPaymenMethod().toString());
        preOrderRepository.save(preOrder);

        return ServiceResult.success(preOrder, "Payment Success");
    }

    @Override
    @Transactional
    public ServiceResult<PreOrder> payOfflineDeposit(Long preorderId){
        User currentUser = generalService.getCurrentUser();
        if(preorderId == null)
            throw new RequestNullException("preorderId is null");
        PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndStatus(preorderId, currentUser.getBranchId(), String.valueOf(NOT_PAID)).orElse(null);
        if (preOrder == null)
            throw new NotFound("PreOrder not found");
        if(preOrder.getDepositAmount() == null)
            throw new BadRequestException("Deposit amount is null");
        preOrder.setDepositStatus(String.valueOf(CASH_PAID));
        preOrder.setUpdatedAt(LocalDateTime.now());
        preOrderRepository.save(preOrder);
        return ServiceResult.success(preOrder, "AddToCartResponse successfully");
    }

    @Override
    @Transactional
    public ServiceResult<PreOrder> payOfflineSuccess(Long preorderId, boolean loyalty) {
        User currentUser = generalService.getCurrentUser();
        if (preorderId == null)
            throw new RequestNullException("preorderId is null");
        PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndStatus(preorderId, currentUser.getBranchId(), String.valueOf(READY)).orElse(null);
        if (preOrder == null)
            throw new NotFound("PreOrder not found");

        if(loyalty){
            if(preOrder.getCustomerId() != null){
                customerService.updateCustomerAfterPayment(preOrder.getCustomerId(), preOrder.getDiscountAmount(), null, preOrder);
            }
        }

        preOrder.setStatus(String.valueOf(PAID));
        preOrder.setPaymentMethod(String.valueOf(CASH));
        preOrder.setUpdatedAt(LocalDateTime.now());
        preOrderRepository.save(preOrder);
        Boolean updateWarehouse = warehouseService.updateWarehouseByPreOrderId(preorderId);
        if (!updateWarehouse) {
            throw new NotFound("Update Warehouse failed");
        }
        return ServiceResult.success(preOrder, "AddToCartResponse successfully");
    }

    @Override
    public ServiceResult<Page<PreOrder>> searchByDeliverDate(LocalDate deliveryDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "deliveryTime"));
        Page<PreOrder> result = preOrderRepository.findByDeliveryDate(deliveryDate,pageable);
        return ServiceResult.success(result,"Get All Pre Order Details");
    }

    @Override
    public ServiceResult<PreOrder> verifyPayment(Long preorderId){
        PreOrder preOrder = preOrderRepository.findByPreorderId(preorderId).orElse(null);
        if (preOrder == null) {
            return ServiceResult.fail("404", "Not found order");
        }
        if (!preOrder.getStatus().equals(String.valueOf(DONE))) {

            return ServiceResult.fail("404", "Order not yet done");
        }
        return ServiceResult.success(preOrder, "Verify payment successfully");
    }
}
