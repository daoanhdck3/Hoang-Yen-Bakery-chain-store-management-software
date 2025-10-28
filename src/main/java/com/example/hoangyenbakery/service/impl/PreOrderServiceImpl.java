package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.preorder.ListProductPreOrderReq;
import com.example.hoangyenbakery.entity.dto.request.preorder.PreOrderReq;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ProductionShift;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.PreOrderService;
import com.example.hoangyenbakery.service.ProductionPlanService;
import com.example.hoangyenbakery.utils.GeneralService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PreOrderServiceImpl implements PreOrderService {

    @Autowired
    private PreOrderRepository preOrderRepository;
    @Autowired
    private GeneralService generalService;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private PreOrderDetailRepository preOrderDetailRepository;
    @Autowired
    private ProductionPlanService productionPlanService;
    @Autowired
    private ProductionPlanDetailRepository productionPlanDetailRepository;
    @Autowired
    private RecipeRepository recipeRepository;

    @Override
    public ServiceResult<Page<PreOrder>> getAllPreOrders(int page,int size) {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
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
                .branchId(preOrderReq.getBranchId())
                .deliveryDate(preOrderReq.getShipDate())
                .deliveryTime(preOrderReq.getShipTime())
                .note(preOrderReq.getNote())
                .preorderId(null)
                .createdAt(LocalDateTime.now())
                .build();

        preOrderRepository.save(preOrder);

        //thêm vào kế hoạch sản xuất(nếu có kế hoạch rồi thì thêm vào kế hoạch nếu chưa có thì tạo mới)
        ProductionPlan plan = new ProductionPlan();

        ProductionShift productionShift = generalService.getProductionShift(preOrderReq.getShipTime());
        if (ProductionShift.AM.equals(productionShift)) {
            plan.setPlanDate(preOrderReq.getShipDate().minusDays(1));
            plan.setProductionShift(ProductionShift.PM.toString());
        } else {
            plan.setPlanDate(preOrderReq.getShipDate());
            plan.setProductionShift(ProductionShift.AM.toString());
        }
        plan.setCreatedAt(LocalDateTime.now());

        ServiceResult<ProductionPlan> planServiceResult = productionPlanService.findOrInitializeProductionPlanAuto(plan);


        List<Long> productIds = preOrderReq.getListProductPreOrderReq()
                .stream()
                .map(ListProductPreOrderReq::getProductId)
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productRepository
                .findByProductIdIn(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));
        Map<Long, Recipe> recipeMap = recipeRepository
                .findByIsDeletedFalseAndProductIdIn(productIds)
                .stream()
                .collect(Collectors.toMap(Recipe::getProductId, p -> p));

        //tạo pre-order chi tiết và plan chi tiết
        List<PreOrderDetail> preOrderDetails = new ArrayList<>();
        List<ProductionPlanDetail> productionPlanDetails = new ArrayList<>();
        for (ListProductPreOrderReq i :  preOrderReq.getListProductPreOrderReq()) {
            PreOrderDetail preOrderDetail = PreOrderDetail.builder()
                    .preorderId(preOrder.getPreorderId())
                    .productId(i.getProductId())
                    .quantity(i.getQuantity())
                    .unitPrice(productMap.get(i.getProductId()).getPrice())
                    .note(i.getNote())
                    .createdAt(preOrder.getCreatedAt())
                    .build();

            ProductionPlanDetail productionPlanDetail = ProductionPlanDetail.builder()
                    .productId(i.getProductId())
                    .quantity(i.getQuantity())
                    .note(i.getNote())
                    .recipeId(recipeMap.get(i.getProductId()).getRecipeId())
                    .planId(planServiceResult.getData().getPlanId())
                    .createdAt(preOrder.getCreatedAt())
                    //TODO: sửa createBy
                    .isDeleted(false)
                    .build();

            productionPlanDetails.add(productionPlanDetail);
            preOrderDetails.add(preOrderDetail);
        }
        preOrderDetailRepository.saveAll(preOrderDetails);
        productionPlanDetailRepository.saveAll(productionPlanDetails);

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
}
