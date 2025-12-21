package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromHQ;
import com.example.hoangyenbakery.entity.dto.request.warehouse.WarehouseRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.order.LowStockProductResponse;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.entity.enums.PreOrderStatus;
import com.example.hoangyenbakery.entity.enums.ProductStatus;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.WarehouseService;
import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.example.hoangyenbakery.entity.enums.OrderStatus.DONE;
import static com.example.hoangyenbakery.entity.enums.PreOrderStatus.PAID;

@Service
@AllArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;
    private final GeneralService generalService;
    private final ApproveMatrixService approveMatrixService;
    private final EmployeeRepository employeeRepository;
    private final PreOrderRepository preOrderRepository;
    private final PreOrderDetailRepository preOrderDetailRepository;

    @Override
    @Transactional
    public Boolean updateWarehouseByOrderId(Long orderId) {

        if (orderId == null)
            throw new RequestNullException("orderId is null");
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Order order = orderRepository.findByOrderIdAndBranchIdAndStatusAndIsDeletedFalse(orderId, employee.getBranchId(), String.valueOf(DONE))
                .orElse(null);
        if (order == null)
            throw new RequestNullException("order is null");

        List<OrderDetail> orderDetails =
                orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(orderId);

        if (orderDetails.isEmpty())
            throw new RequestNullException("orderDetail is empty");

        Long branchId = order.getBranchId();

        for (OrderDetail detail : orderDetails) {

            Product productItem = productRepository.findById(detail.getProductId())
                    .orElseThrow(() -> new RequestNullException(
                            "Product not found: " + detail.getProductId()));

            String productCode = productItem.getProductCode();

            List<Product> productList = productRepository
                    .findAllByIsDeletedIsFalseAndProductCodeAndBranchIdAndStatusAndEndDateAfterAndQuantityGreaterThanOrderByCreatedDateAsc(
                            productCode,
                            branchId,
                            ProductStatus.APPROVED.toString(),
                            LocalDate.now(),
                            0
                    );

            if (productList.isEmpty())
                throw new RequestNullException("No product records for code " + productCode);

            int needed = detail.getQuantity().intValue();

            for (Product p : productList) {

                if (needed <= 0) break;

                int available = p.getQuantity() == null ? 0 : p.getQuantity(); // nếu Integer
                // int available = p.getQuantity() == null ? 0 : p.getQuantity().intValue(); // nếu BigDecimal

                if (available <= 0) continue;

                if (available >= needed) {
                    p.setQuantity(available - needed);
                    needed = 0;
                } else {
                    p.setQuantity(0);
                    needed -= available;
                }

                p.setModifiedDate(LocalDateTime.now());
                p.setModifiedBy("SYSTEM");
                productRepository.save(p);
            }

            if (needed > 0) {
                throw new RequestNullException("Not enough stock for productCode " + productCode);
            }
        }

        return true;
    }

    @Override
    @Transactional
    public Boolean updateWarehouseByPreOrderId(Long preorderId) {

        if (preorderId == null)
            throw new RequestNullException("orderId is null");
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndStatusAndIsDeletedIsFalse(preorderId, employee.getBranchId(), String.valueOf(PAID))
                .orElse(null);
        if (preOrder == null)
            throw new RequestNullException("preOrder is null");

        List<PreOrderDetail> preOrderDetails =
                preOrderDetailRepository.findAllByPreorderId(preOrder.getPreorderId());

        if (preOrderDetails.isEmpty())
            throw new RequestNullException("orderDetail is empty");

        Long branchId = preOrder.getBranchId();

        for (PreOrderDetail detail : preOrderDetails) {

            String productCode = detail.getProductCode();

            List<Product> productList = productRepository
                    .findAllByIsDeletedIsFalseAndProductCodeAndBranchIdAndStatusAndEndDateAfterAndQuantityGreaterThanOrderByCreatedDateAsc(
                            productCode,
                            branchId,
                            ProductStatus.APPROVED.toString(),
                            LocalDate.now(),
                            0
                    );

            if (productList.isEmpty())
                throw new RequestNullException("No product records for code " + productCode);

            int needed = detail.getQuantity();

            for (Product p : productList) {

                if (needed <= 0) break;

                int available = p.getQuantity() == null ? 0 : p.getQuantity(); // nếu Integer
                // int available = p.getQuantity() == null ? 0 : p.getQuantity().intValue(); // nếu BigDecimal

                if (available <= 0) continue;

                if (available >= needed) {
                    p.setQuantity(available - needed);
                    needed = 0;
                } else {
                    p.setQuantity(0);
                    needed -= available;
                }

                p.setModifiedDate(LocalDateTime.now());
                p.setModifiedBy("SYSTEM");
                productRepository.save(p);
            }

            if (needed > 0) {
                throw new RequestNullException("Not enough stock for productCode " + productCode);
            }
        }

        return true;
    }

    @Transactional
    public ServiceResult<?> addProductsToWarehouse(List<WarehouseRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new RequestNullException("No warehouse data provided");
        }

        List<Warehouse> savedWarehouses = new ArrayList<>();

        for (WarehouseRequest req : requests) {
            if (req.getProductId() == null || req.getBranchId() == null)
                throw new RequestNullException("Product Id and Branch Id is null");

            Product product = productRepository.findByProductIdAndIsDeletedFalse(req.getProductId()).orElse(null);
            if (product == null)
                throw new RequestNullException("Product Id not found");

            Warehouse existing = warehouseRepository
                    .findByBranchIdAndProductIdAndIsDeletedFalse(req.getBranchId(), req.getProductId())
                    .orElse(null);

            Warehouse warehouse;
            if (existing == null) {
                warehouse = new Warehouse();
                warehouse.setCreatedDate(LocalDateTime.now());
                warehouse.setCreatedBy("system");
            } else {
                warehouse = existing;
                warehouse.setModifiedDate(LocalDateTime.now());
                warehouse.setModifiedBy("system");
                warehouse.setQuantity(warehouse.getQuantity().add(req.getQuantity()));
            }

            warehouse.setBranchId(req.getBranchId());
            warehouse.setProductId(req.getProductId());
            warehouse.setQuantity(req.getQuantity());
            warehouse.setWarehouseCode(req.getWarehouseCode());
            warehouse.setWarehouseName(req.getWarehouseName());
            warehouse.setLocation(req.getLocation());
            warehouse.setWarehouseType(req.getWarehouseType());
            warehouse.setStartDate(req.getStartDate() != null ? req.getStartDate() : LocalDate.now());
            warehouse.setEndDate(req.getEndDate() != null ? req.getEndDate() : LocalDate.of(9999, 12, 31));
            warehouse.setIsCurrent(req.getIsCurrent() != null ? req.getIsCurrent() : true);
            warehouse.setIsDeleted(false);

            savedWarehouses.add(warehouseRepository.save(warehouse));
        }

        return ServiceResult.success(savedWarehouses, "Products added/updated in warehouse successfully");
    }

    @Transactional
    public ServiceResult<?> updateWarehouse(WarehouseRequest req) {
        if (req.getWarehouseId() == null)
            throw new RequestNullException("Warehouse Id is null");

        Warehouse warehouse = warehouseRepository.findById(req.getWarehouseId())
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        warehouse.setModifiedDate(LocalDateTime.now());
        warehouse.setModifiedBy("system");

        if (req.getWarehouseName() != null)
            warehouse.setWarehouseName(req.getWarehouseName());
        if (req.getLocation() != null)
            warehouse.setLocation(req.getLocation());
        if (req.getQuantity() != null)
            warehouse.setQuantity(req.getQuantity());
        if (req.getWarehouseType() != null)
            warehouse.setWarehouseType(req.getWarehouseType());

        warehouseRepository.save(warehouse);

        return ServiceResult.success(warehouse, "Warehouse updated successfully");
    }

    @Transactional
    @Override
    public ServiceResult<Applications> importProducts(ImportProductFromHQ importProductFromHQ) {
        List<Long> productIds = importProductFromHQ.getRealQuantityReciver().keySet().stream().collect(Collectors.toList());
        List<Product> listProductReciver = productRepository.findByProductIdIn(productIds);

        List<Long> preOrderDetailId = listProductReciver.stream()
                .map(Product::getPreOrderDetailId)
                .collect(Collectors.toList());

        List<PreOrderDetail> preOrderDetailList = preOrderDetailRepository.findAllById(preOrderDetailId);
        for(PreOrderDetail preOrderDetail : preOrderDetailList){
            preOrderDetail.setStatus(PreOrderStatus.REQUEST_IMPORT.toString());
        }
        preOrderDetailRepository.saveAll(preOrderDetailList);

        Set<Long> preorderIds = preOrderDetailList.stream()
                .map(p -> p.getPreorderId())
                .collect(Collectors.toSet());

        List<PreOrder> preOrders = preOrderRepository.findAllById(preorderIds);

        // Update status cho PreOrder
        for (PreOrder preOrder : preOrders) {
            preOrder.setStatus(PreOrderStatus.REQUEST_IMPORT.toString());
        }

        preOrderRepository.saveAll(preOrders);

        List<Product> listSave = new ArrayList<>();
        for (Product product : listProductReciver) {
            product.setQuantity(importProductFromHQ.getRealQuantityReciver().get(product.getProductId()));

            listSave.add(product);
        }
        productRepository.saveAll(listProductReciver);

        Applications applications = Applications.builder()
                .applicationCode(generalService.generateApplicationCode())
                .applicationName("Biên bản nhập thành phẩm")
                .createdBy(generalService.getCurrentUser().getUsername())
                .createdDate(LocalDateTime.now())
                .requestingDepartment(ModuleCode.POS.name())
                .entityId(importProductFromHQ.getSendId())
                .entityCode(importProductFromHQ.getSendCode())
                .entityName("com.example.hoangyenbakery.repository.ProductSendRepository")
                .beanName(ApprovalBeanName.IMPORT_PRODUCT.toString())
                .build();

        approveMatrixService.createRequest(applications,
                ModuleCode.POS,
                ApprovalBeanName.IMPORT_PRODUCT);

        return ServiceResult.success(applications, "Products imported successfully");
    }

    @Override
    public ServiceResult<List<LowStockProductResponse>> getLowStockProducts() {
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        List<LowStockProductResponse> lowStockProductResponses = warehouseRepository.findLowStockProducts(employee.getBranchId());
        return ServiceResult.success(lowStockProductResponses, "Done get list of low stock products");
    }


}
