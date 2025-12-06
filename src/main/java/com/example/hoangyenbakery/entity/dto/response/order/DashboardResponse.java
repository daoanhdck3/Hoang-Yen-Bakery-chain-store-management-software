package com.example.hoangyenbakery.entity.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardResponse {
    private OrderDashboardResponse order;
    private PreorderDashboardResponse preorder;
    private Long totalOrdersWeek;
    private Long totalOrdersMonth;
    private BigDecimal totalPriceWeek;
    private BigDecimal totalPriceMonth;
}
