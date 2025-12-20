package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Order;
import com.example.hoangyenbakery.entity.PreOrder;
import com.example.hoangyenbakery.entity.PreOrderDetail;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.PlanDetailRes;
import com.example.hoangyenbakery.entity.dto.response.PreOrderSendCountShift;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.preorder.PreOrderResponse;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.service.PreOrderService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/pre-order")
@AllArgsConstructor
public class PreOrderController {

    private final PreOrderService preOrderService;

    @GetMapping()
    public ResponseEntity<ApiResponse<Page<PreOrderResponse>>> getAllPreOrder(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ServiceResult<Page<PreOrderResponse>> result = preOrderService.getAllPreOrders(page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("/branch")
    public ResponseEntity<ApiResponse<Page<PreOrderResponse>>> getAllPreOrderByBranch(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ServiceResult<Page<PreOrderResponse>> result = preOrderService.getAllPreOrdersByBranchId(page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @PostMapping()
    public ResponseEntity<ApiResponse<PreOrder>> createNewPreOrder(@RequestBody PreOrderReq preOrderReq) {
        ServiceResult<PreOrder> result = preOrderService.createNewPreOrder(preOrderReq);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("/to-production")
    public ResponseEntity<ApiResponse<Page<PlanDetailRes>>> getAllPreOrders(
            @RequestParam() LocalDate shipDate,
            @RequestParam() ProductionShift shift,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        ServiceResult<Page<PlanDetailRes>> result = preOrderService.getAllPreOrderDetails(shipDate,shift, page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/send")
    private ResponseEntity<ApiResponse<List<PreOrderSendCountShift>>> getAllPreOrdersByBranch(){
        ServiceResult<List<PreOrderSendCountShift>> result = preOrderService.getAllPreOrderDetailsByBranch();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @PostMapping("/send-details")
    public ResponseEntity<ApiResponse<List<PreOrderDetail>>> getAllPreOrdersByBranchDetail(
            @RequestBody List<Long> ids) {

        ServiceResult<List<PreOrderDetail>> result = preOrderService.getPreorderDetailByIds(ids);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("/detail-by/{preOrderId}")
    public ResponseEntity<ApiResponse<List<PreOrderDetail>>> getPreOrderDetailById(@PathVariable Long preOrderId) {
        ServiceResult<List<PreOrderDetail>> result = preOrderService.getPreorderDetailByPreOrderId(preOrderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @PostMapping("/payment-deposit/{preOrderId}")
    public ResponseEntity<ApiResponse<PreOrder>> paymentDepositProcess(@PathVariable Long preOrderId) {
        ServiceResult<PreOrder> result = preOrderService.payOfflineDeposit(preOrderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @PostMapping("/payment-offline/{preOrderId}")
    public ResponseEntity<ApiResponse<PreOrder>> paymentProcess(@PathVariable Long preOrderId,
                                                                @RequestParam(defaultValue = "false", required = false) boolean loyalty){
        ServiceResult<PreOrder> result = preOrderService.payOfflineSuccess(preOrderId, loyalty);
//        ServiceResult<PreOrder> result = preOrderService.paymentProcess(preOrderId,paymentPreOrderReq);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }

    @GetMapping("/verify-payment/{preorderId}")
    public ResponseEntity<ApiResponse<?>> verifyPayment(@PathVariable("preorderId") Long preorderId) {
        ServiceResult<PreOrder> result = preOrderService.verifyPayment(preorderId);
        if (result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));

    }

    @GetMapping("/search-by-delivery-date")
    public ResponseEntity<ApiResponse<Page<PreOrder>>> getAllPreOrdersByDeliveryDate(
            @RequestParam LocalDate deliveryDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ServiceResult<Page<PreOrder>> result = preOrderService.searchByDeliverDate(deliveryDate,page, size);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(),result.getMessage()));
    }
}
