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
public class OrderDashboardResponse {
    private Long ordersPerDay1;
    private Long ordersPerDay2;
    private Long ordersPerDay3;
    private Long ordersPerWeek;
    private Long ordersPerMonth;

    private BigDecimal totalAmountPerDay1;
    private BigDecimal totalAmountPerDay2;
    private BigDecimal totalAmountPerDay3;
    private BigDecimal totalAmountPerWeek;
    private BigDecimal totalAmountPerMonth;
}
