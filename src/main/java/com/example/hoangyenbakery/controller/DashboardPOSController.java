package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.order.DashboardResponse;
import com.example.hoangyenbakery.entity.dto.response.order.LowStockProductResponse;
import com.example.hoangyenbakery.entity.dto.response.order.OrderResponse;
import com.example.hoangyenbakery.service.OrderService;
import com.example.hoangyenbakery.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardPOSController {

    private final OrderService orderService;
    private final WarehouseService warehouseService;

    @GetMapping("/order-number")
    public ResponseEntity<ApiResponse<DashboardResponse>> getOrderDashboard() {
        ServiceResult<DashboardResponse> result = orderService.getOrderDashboard();
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/dashboard-number")
    public ResponseEntity<ApiResponse<?>> getOrderDashboardFilter(
            @RequestParam(defaultValue = "false", required = false) boolean branch,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {

        ServiceResult<?> result = orderService.getOrderDashboardByBranch(branch, startDate, endDate
    );
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/product-low-stock")
    public ResponseEntity<ApiResponse<List<LowStockProductResponse>>> getLowStockProducts() {
        ServiceResult<List<LowStockProductResponse>> result = warehouseService.getLowStockProducts();
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/order/search")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> searchOrderList(@PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                                                                            @RequestParam String search,
                                                                            Pageable pageable) {
        ServiceResult<Page<OrderResponse>> result = orderService.searchOrderList(search, pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @GetMapping("/order/order-price-range")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> searchListOrderByPriceRange(@PageableDefault(page = 0, size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                                                                                        @RequestParam BigDecimal minPrice,
                                                                                        @RequestParam BigDecimal maxPrice,
                                                                                        Pageable pageable) {
        ServiceResult<Page<OrderResponse>> result = orderService.searchListOrderByPriceRange(minPrice, maxPrice, pageable);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
