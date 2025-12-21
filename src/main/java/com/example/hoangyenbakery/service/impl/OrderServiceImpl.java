package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.request.order.AddToCartRequest;
import com.example.hoangyenbakery.entity.dto.request.ProductCartRequest;
import com.example.hoangyenbakery.entity.dto.response.order.*;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.exception.InternalServerError;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.exception.RequestNullException;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.CustomerService;
import com.example.hoangyenbakery.service.OrderService;
import com.example.hoangyenbakery.service.WarehouseService;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.config.PayOSFactory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.example.hoangyenbakery.entity.enums.OrderStatus.*;
import static com.example.hoangyenbakery.entity.enums.PaymenMethod.BANK_TRANSFER;
import static com.example.hoangyenbakery.entity.enums.PaymenMethod.CASH;
import static com.example.hoangyenbakery.entity.enums.PreOrderStatus.READY;
import static com.example.hoangyenbakery.entity.enums.TransactionType.DEPOSIT;
import static com.example.hoangyenbakery.entity.enums.TransactionType.PAYMENT;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final PreOrderRepository preOrderRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final GeneralService generalService;
    private final EmployeeRepository employeeRepository;
    private final PayOSFactory payOSFactory;

    private final WarehouseService warehouseService;
    private final CustomerService customerService;
    private final SystemVarRepository systemVarRepository;

    private final BranchRepository branchRepository;

    private String getReturnUrl(){
        return systemVarRepository
                .findByVarName("return_url")
                .orElseThrow(() -> new NotFound("not found var"))
                .getVarValue();
    }
    private String getCancelUrl(){
        return systemVarRepository
                .findByVarName("cancel_url")
                .orElseThrow(() -> new NotFound("not found var"))
                .getVarValue();
    }

    @Override
    @Transactional
    public ServiceResult<AddToCartResponse> addToCart(AddToCartRequest request) {
        if (request == null || request.getDetail() == null || request.getDetail().isEmpty())
            throw new RequestNullException("AddToCartRequest");

        Customer customer = null;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId()).orElse(null);
        }
        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());
        Order order = null;
        if (customer != null) {
            order = orderRepository.findByCustomerIdAndStatusAndIsDeletedFalse(
                    customer.getCustomerId(), String.valueOf(PENDING)
            ).orElse(null);
        }

        if (order == null) {
            Order newOrder = new Order();
            if (customer != null) {
                newOrder.setCustomerId(customer.getCustomerId());
            } else {
                newOrder.setCustomerId(null);
            }
            newOrder.setBranchId(employee.getBranchId());
            newOrder.setEmployeeId(employee.getEmployeeId());
            newOrder.setStatus(String.valueOf(PENDING));
            newOrder.setTotalAmount(BigDecimal.ZERO);
            newOrder.setNetAmount(BigDecimal.ZERO);

            order = orderRepository.save(newOrder);
        }

        Long branchId = employee.getBranchId();

        for (ProductCartRequest item : request.getDetail()) {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

            boolean existsInBranch = productRepository
                    .existsByProductCodeAndBranchIdAndIsDeletedFalse(product.getProductCode(), branchId);

            if (!existsInBranch) {
                throw new NotFound("Product " + product.getProductName() + " is not available in this branch");
            }

            Long stockAvailable = productRepository.getTotalQuantityByProductCodeAndBranch(
                    product.getProductCode(), branchId
            );

            BigDecimal currentInCart = orderDetailRepository
                    .getCurrentQuantityInCart(order.getOrderId(), product.getProductId());

            BigDecimal required = currentInCart.add(item.getQuantity());

            if (required.longValue() > stockAvailable) {
                throw new RuntimeException(
                        "Not enough stock for product: " + product.getProductName()
                                + ". Available: " + stockAvailable
                                + ", Required: " + required
                );
            }

            Optional<OrderDetail> existingDetailOpt = orderDetailRepository
                    .findByOrderIdAndProductIdAndIsDeletedFalse(order.getOrderId(), item.getProductId());

            OrderDetail detail;
            if (existingDetailOpt.isPresent()) {
                detail = existingDetailOpt.get();
                detail.setQuantity(detail.getQuantity().add(item.getQuantity()));
            } else {
                detail = new OrderDetail();
                detail.setOrderId(order.getOrderId());
                detail.setProductId(item.getProductId());
                detail.setQuantity(item.getQuantity());
                detail.setUnitPrice(product.getPrice());
            }

            orderDetailRepository.save(detail);
        }

        BigDecimal total = orderDetailRepository.calculateTotalAmount(order.getOrderId());
        order.setTotalAmount(total);
        order.setNetAmount(total.subtract(
                order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO
        ));
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        AddToCartResponse response = convertToAddToCartResponse(order);

        return ServiceResult.success(response, "AddToCartResponse successfully");
    }

    @Override
    @Transactional
    public ServiceResult<AddToCartResponse> payOfflineSuccess(Long orderId, boolean loyalty) {
        if (orderId == null)
            throw new RequestNullException("orderId is null");
        Order order = orderRepository.findByOrderIdAndStatus(orderId, String.valueOf(PENDING)).orElse(null);
        if (order == null)
            order = orderRepository.findByOrderIdAndStatus(orderId, String.valueOf(WAITING_PAYMENT)).orElse(null);
        if (order == null)
            throw new NotFound("Order not found");

        if(loyalty){
            if(order.getCustomerId() != null){
                customerService.updateCustomerAfterPayment(order.getCustomerId(), order.getDiscountAmount(), order, null);
            }
        }

        order.setStatus(String.valueOf(DONE));
        order.setPaymentMethod(String.valueOf(CASH));
        order.setPaidTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        AddToCartResponse response = convertToAddToCartResponse(order);
        Boolean updateWarehouse = warehouseService.updateWarehouseByOrderId(orderId);
        if (!updateWarehouse) {
            throw new NotFound("Update Warehouse failed");
        }
        return ServiceResult.success(response, "AddToCartResponse successfully");
    }

    @Override
    @Transactional
    public ServiceResult<CreatePaymentLinkResponse> createPaymentLink(Long orderId,
                                                                      boolean loyalty,
                                                                      boolean orderPreorder,
                                                                      boolean depositPreorder) {
        try {
            User currentUser = generalService.getCurrentUser();
            Employee employee = employeeRepository.findByUserId(currentUser.getId());
            Branch config = branchRepository.findById(currentUser.getBranchId())
                    .orElseThrow(() -> new RuntimeException("Payment config not found"));

            PayOS payOS = payOSFactory.create(config);
            if(depositPreorder){
                PreOrder preOrder = preOrderRepository.findByPreorderIdAndBranchIdAndIsDeletedIsFalse(
                        orderId,
                        employee.getBranchId()
                ).orElse(null);

                assert preOrder != null;
                BigDecimal totalAmount = preOrder.getTotalAmount();

                BigDecimal depositAmount = preOrder.getDepositAmount();
                if(depositAmount == null)
                    throw new BadRequestException("Deposit amount is null");
                long orderCode = System.currentTimeMillis() / 1000;
                long depositAmountResult = depositAmount.longValue();
                String productName = "Thanh toán đơn trả trước #" + preOrder.getPreorderId();
                PaymentLinkItem item = PaymentLinkItem.builder()
                        .name(productName)
                        .quantity(1)
                        .price(depositAmountResult)
                        .build();

                CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                        .orderCode(orderCode)
                        .description("Order " + preOrder.getPreorderId())
                        .amount(depositAmountResult)
                        .item(item)
                        .returnUrl(getReturnUrl())
                        .cancelUrl(getCancelUrl())
                        .build();

                CreatePaymentLinkResponse data = payOS.paymentRequests().create(paymentData);

                preOrderRepository.save(preOrder);

                PaymentTransaction paymentTransaction = new PaymentTransaction();
                paymentTransaction.setPreorderId(preOrder.getPreorderId());
                paymentTransaction.setAmount(BigDecimal.valueOf(depositAmountResult));
                paymentTransaction.setTransactionType(String.valueOf(DEPOSIT));
                paymentTransaction.setPaymentMethod(String.valueOf(BANK_TRANSFER));
                paymentTransaction.setTransactionDate(LocalDateTime.now());
                paymentTransaction.setStatus(String.valueOf(PENDING));
                paymentTransaction.setReferenceNo(String.valueOf(orderCode));

                paymentTransactionRepository.save(paymentTransaction);

                return ServiceResult.success(data, "Payment link has been created successfully");
            }

            if (!orderPreorder) {
                Order order = orderRepository.findByOrderIdAndBranchIdAndStatusAndIsDeletedFalse(
                        orderId,
                        employee.getBranchId(),
                        String.valueOf(PENDING)
                ).orElse(null);

                assert order != null;

                long amount = order.getTotalAmount().longValue();
                long orderCode = System.currentTimeMillis() / 1000;
                String productName = "Thanh toán đơn hàng #" + order.getOrderId();

                if (loyalty && order.getCustomerId() != null) {

                    Customer customer = customerRepository.findById(order.getCustomerId()).orElse(null);

                    if (customer != null) {

                        int points = customer.getLoyaltyPoints() == null ? 0 : customer.getLoyaltyPoints();

                        // 1000 points = 1000 VND
                        long maxDiscount = (points / 1000) * 1000;

                        BigDecimal total = order.getTotalAmount();
                        BigDecimal discount = BigDecimal.valueOf(maxDiscount);

                        // không cho vượt tổng
                        if (discount.compareTo(total) > 0) {
                            discount = total;
                        }

                        order.setDiscountAmount(discount);

                        BigDecimal net = total.subtract(discount);
                        order.setNetAmount(net);

                        amount = net.longValue();

                        orderRepository.save(order);
                    }
                }

                PaymentLinkItem item = PaymentLinkItem.builder()
                        .name(productName)
                        .quantity(1)
                        .price(amount)
                        .build();

                CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                        .orderCode(orderCode)
                        .description("Order " + order.getOrderId() + " - KH " + order.getCustomerId())
                        .amount(amount)
                        .item(item)
                        .returnUrl(getReturnUrl())
                        .cancelUrl(getCancelUrl())
                        .build();

                CreatePaymentLinkResponse data = payOS.paymentRequests().create(paymentData);

                order.setStatus(String.valueOf(WAITING_PAYMENT));
//                order.setPaymentMethod(String.valueOf(BANK_TRANSFER));
                orderRepository.save(order);

                PaymentTransaction paymentTransaction = new PaymentTransaction();
                paymentTransaction.setOrderId(order.getOrderId());
                paymentTransaction.setAmount(BigDecimal.valueOf(amount));
                paymentTransaction.setTransactionType(String.valueOf(PAYMENT));
                paymentTransaction.setPaymentMethod(String.valueOf(BANK_TRANSFER));
                paymentTransaction.setTransactionDate(LocalDateTime.now());
                paymentTransaction.setStatus(String.valueOf(PENDING));
                paymentTransaction.setReferenceNo(String.valueOf(orderCode));

                paymentTransactionRepository.save(paymentTransaction);

                return ServiceResult.success(data, "Payment link has been created successfully");
            }else {
                PreOrder preOrder = preOrderRepository
                        .findByPreorderIdAndBranchIdAndStatusAndIsDeletedIsFalse(
                                orderId,
                                employee.getBranchId(),
                                String.valueOf(READY)
                        )
                        .orElseThrow(() -> new BadRequestException("PreOrder not found"));

                long orderCode = System.currentTimeMillis() / 1000;
                String productName = "Thanh toán đơn hàng #" + preOrder.getPreorderId();

                BigDecimal total = preOrder.getTotalAmount();
                BigDecimal promoDiscount = preOrder.getDiscountAmount() == null
                        ? BigDecimal.ZERO
                        : preOrder.getDiscountAmount();

                BigDecimal deposit = preOrder.getDepositAmount() == null
                        ? BigDecimal.ZERO
                        : preOrder.getDepositAmount();

                // Tổng còn lại trước loyalty
                BigDecimal netOriginal = total.subtract(promoDiscount);
                BigDecimal payable = netOriginal.subtract(deposit);

                if (payable.compareTo(BigDecimal.ZERO) < 0) {
                    payable = BigDecimal.ZERO;
                }

                BigDecimal loyaltyDiscount = BigDecimal.ZERO;

                if (loyalty && preOrder.getCustomerId() != null) {
                    Customer customer = customerRepository
                            .findById(preOrder.getCustomerId())
                            .orElse(null);

                    if (customer != null) {
                        int points = customer.getLoyaltyPoints() == null
                                ? 0
                                : customer.getLoyaltyPoints();

                        long maxDiscount = (points / 1000) * 1000;
                        loyaltyDiscount = BigDecimal.valueOf(maxDiscount);

                        if (loyaltyDiscount.compareTo(payable) > 0) {
                            loyaltyDiscount = payable;
                        }
                    }
                }

                BigDecimal finalPayment = payable.subtract(loyaltyDiscount);

                if (finalPayment.compareTo(BigDecimal.ZERO) < 0) {
                    finalPayment = BigDecimal.ZERO;
                }

                preOrder.setNetAmount(netOriginal);
                preOrder.setDiscountAmount(promoDiscount.add(loyaltyDiscount));
                preOrderRepository.save(preOrder);

                long amount = finalPayment.longValueExact();

                PaymentLinkItem item = PaymentLinkItem.builder()
                        .name(productName)
                        .quantity(1)
                        .price(amount)
                        .build();

                CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                        .orderCode(orderCode)
                        .description("PreOrder " + preOrder.getPreorderId())
                        .amount(amount)
                        .item(item)
                        .returnUrl(getReturnUrl())
                        .cancelUrl(getCancelUrl())
                        .build();

                CreatePaymentLinkResponse data = payOS.paymentRequests().create(paymentData);

                PaymentTransaction paymentTransaction = new PaymentTransaction();
                paymentTransaction.setPreorderId(preOrder.getPreorderId());
                paymentTransaction.setAmount(finalPayment);
                paymentTransaction.setTransactionType(String.valueOf(PAYMENT));
                paymentTransaction.setPaymentMethod(String.valueOf(BANK_TRANSFER));
                paymentTransaction.setTransactionDate(LocalDateTime.now());
                paymentTransaction.setStatus(String.valueOf(PENDING));
                paymentTransaction.setReferenceNo(String.valueOf(orderCode));

                paymentTransactionRepository.save(paymentTransaction);

                return ServiceResult.success(data, "Payment link has been created successfully");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new InternalServerError("Internal Server Error");
        }
    }

    @Override
    @Transactional
    public ServiceResult<CartResponse> showCart(Long orderId) {
        //  Order order = orderRepository.findByOrderIdAndStatus(orderId, "PENDING").orElse(null);
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            CartResponse emptyCart = CartResponse.builder()
                    .items(Collections.emptyList())
                    .totalAmount(BigDecimal.ZERO)
                    .discountAmount(BigDecimal.ZERO)
                    .netAmount(BigDecimal.ZERO)
                    .status("EMPTY")
                    .build();
            throw new NotFound("Order not found");
        }

        List<OrderDetail> details = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(order.getOrderId());

        List<CartItemResponse> itemResponses = details.stream().map(detail -> {
            Product product = productRepository.findById(detail.getProductId()).orElse(null);
            return CartItemResponse.builder()
                    .productId(detail.getProductId())
                    .productName(product != null ? product.getProductName() : "Unknown Product")
                    .quantity(detail.getQuantity())
                    .unitPrice(detail.getUnitPrice())
                    .subtotal(detail.getSubtotal())
                    .build();
        }).collect(Collectors.toList());


        String custName = "Khách lẻ";
        if (order.getCustomerId() != null) {
            Customer c = customerRepository.findById(order.getCustomerId()).orElse(null);
            if (c != null) custName = c.getFullName();
        }

        CartResponse cartResponse = CartResponse.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .netAmount(order.getNetAmount())
                .paymentMethod(order.getPaymentMethod())
                .customerName(custName)
                .items(itemResponses)
                .build();

        return ServiceResult.success(cartResponse, "CartResponse successfully");
    }

    @Override
    public ServiceResult<Order> verifyPayment(Long orderId) {

        Order order = orderRepository.findByOrderId(orderId).orElse(null);
        if (order == null) {
            return ServiceResult.fail("404", "Not found order");
        }
        if (!order.getStatus().equals(String.valueOf(DONE))) {

            return ServiceResult.fail("404", "Order not yet done");
        }
        return ServiceResult.success(order, "Verify payment successfully");

    }

    @Override
    public ServiceResult<Page<OrderResponse>> getOrderList(Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.getListOrder(pageable);
        if (orders.isEmpty()) throw new NotFound("Order not found");
        return ServiceResult.success(orders, "Orders successfully");
    }

    @Override
    public ServiceResult<Page<OrderResponse>> searchOrderList(String search, Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.getListOrder(pageable);
        if (orders.isEmpty()) throw new NotFound("Order not found");
        return ServiceResult.success(orders, "Orders successfully");
    }

    @Override
    public ServiceResult<Page<OrderResponse>> searchListOrderByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.searchListOrderByPriceRange(minPrice, maxPrice, pageable);
        if (orders.isEmpty()) throw new NotFound("Order not found");
        return ServiceResult.success(orders, "Orders successfully");
    }

    @Override
    public ServiceResult<Page<OrderResponse>> getOrdersByCustomerId(Long customerId, Pageable pageable) {
        Page<OrderResponse> orders = orderRepository.getOrdersByCustomerId(customerId, pageable);
        if (orders.isEmpty()) throw new NotFound("Order not found");
        return ServiceResult.success(orders, "Orders successfully");
    }

    @Override
    public ServiceResult<DashboardResponse> getOrderDashboard() {

        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        OrderDashboardResponse orderData =
                orderRepository.getOrderDashboardData(currentUser.getBranchId() == null ? null : currentUser.getBranchId());

        PreorderDashboardResponse preorderData =
                preOrderRepository.getPreorderDashboardData(currentUser.getBranchId() == null ? null : currentUser.getBranchId());

        Long totalOrdersWeek =
                orderData.getOrdersPerWeek() + preorderData.getPreordersPerWeek();

        BigDecimal totalPriceWeek =
                orderData.getTotalAmountPerWeek()
                        .add(preorderData.getTotalAmountPerWeek());

        Long totalOrdersMonth =
                orderData.getOrdersPerMonth() + preorderData.getPreordersPerMonth();

        BigDecimal totalPriceMonth =
                orderData.getTotalAmountPerMonth()
                        .add(preorderData.getTotalAmountPerMonth());

        DashboardResponse response = DashboardResponse.builder()
                .order(orderData)
                .preorder(preorderData)
                .totalOrdersWeek(totalOrdersWeek)
                .totalOrdersMonth(totalOrdersMonth)
                .totalPriceWeek(totalPriceWeek)
                .totalPriceMonth(totalPriceMonth)
                .build();

        return ServiceResult.success(response, "Dashboard data loaded successfully.");
    }


    @Override
    public ServiceResult<?> getOrderDashboardByBranch(
            boolean branch,
            LocalDate startDate,
            LocalDate endDate
    ) {
        Long branchId = null;
        if (branch) {
            User currentUser = generalService.getCurrentUser();
            branchId = currentUser.getBranchId();
        }

        LocalDateTime start;
        LocalDateTime end;

        // --- CASE 1: không truyền gì → hôm nay ---
        if (startDate == null && endDate == null) {
            LocalDate today = LocalDate.now();
            start = today.atStartOfDay();
            end = today.atTime(LocalTime.MAX);
        }
        // --- CASE 2: truyền startDate trùng ---
        else if (startDate == endDate) {
            start = startDate.atStartOfDay();
            end = startDate.atTime(LocalTime.MAX);
        }
        // --- CASE 3: truyền cả 2 ---
        else {
            assert startDate != null;
            if (startDate.isAfter(endDate)) {
                throw new BadRequestException("startDate cannot be after endDate");
            }
            start = startDate.atStartOfDay();
            end = endDate.atTime(LocalTime.MAX);
        }

        // --- Query ---
        BigDecimal totalOrderAmount =
                orderRepository.sumOrderAmount(branchId, start, end);

        BigDecimal totalPreorderAmount =
                preOrderRepository.sumPreorderAmount(branchId, start, end);

        Integer totalOrderCount =
                orderRepository.countOrders(branchId, start, end);

        Integer totalPreorderCount =
                preOrderRepository.countPreorders(branchId, start, end);

        OrderDashboardFilterResponse response = new OrderDashboardFilterResponse();
        response.setTotalOrderAmount(totalOrderAmount);
        response.setTotalPreorderAmount(totalPreorderAmount);
        response.setTotalAmount(totalOrderAmount.subtract(totalPreorderAmount));
        response.setTotalOrderCount(totalOrderCount);
        response.setTotalPreorderCount(totalPreorderCount);
        response.setTotalCount(totalOrderCount + totalPreorderCount);

        return ServiceResult.success(response, "Dashboard data loaded successfully");
    }


    @Override
    public ServiceResult<Page<OrderResponse>> getOrdersByStatus(String status, Pageable pageable) {
        Page<OrderResponse> response = orderRepository.findOrdersByStatus(status, pageable);
        return ServiceResult.success(response, "Orders successfully");
    }

    AddToCartResponse convertToAddToCartResponse(Order order) {
        if (order == null)
            throw new RequestNullException("order is null");
        AddToCartResponse response = new AddToCartResponse();
        response.setOrderId(order.getOrderId());
        response.setMessage("Products added to cart successfully");
        response.setOrderDate(order.getOrderDate());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setNetAmount(order.getNetAmount());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setBranchId(order.getBranchId());
        response.setCustomerId(order.getCustomerId());
        response.setPaymentMethod(order.getPaymentMethod());
        List<OrderDetail> orderDetails = orderDetailRepository.findAllByOrderIdAndIsDeletedFalse(order.getOrderId());
        List<CartItemResponse> itemResponses = new ArrayList<>();
        for (OrderDetail detail : orderDetails) {
            Product product = productRepository.findById(detail.getProductId()).orElse(null);
            if (product == null) continue;

            CartItemResponse itemResponse = new CartItemResponse();
            itemResponse.setProductId(product.getProductId());
            itemResponse.setProductName(product.getProductName());
            itemResponse.setQuantity(detail.getQuantity());
            itemResponse.setUnitPrice(detail.getUnitPrice());
            itemResponse.setSubtotal(detail.getUnitPrice().multiply(detail.getQuantity()));
            itemResponses.add(itemResponse);
        }
        return response;
    }

    @Override
    public ServiceResult<List<Order>> getOrdersByDoneToday() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime startOfNextDay = startOfDay.plusDays(1);
        //date is today
        List<Order> orders = orderRepository.findOrdersByStatusAndCreatedAtBetweenExclusive(
                String.valueOf(DONE), startOfDay, startOfNextDay
        );

        return ServiceResult.success(orders, "Orders retrieved successfully");
    }

    @Override
    public ServiceResult<Page<OrderResponse>> searchOrders(
            Long orderId,
            String phone,
            String status,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        Page<OrderResponse> orders = orderRepository.searchOrders(
                orderId,
                phone,
                status,
                startDate,
                endDate,
                pageable
        );

        return ServiceResult.success(orders, "Search orders successfully");
    }

}
