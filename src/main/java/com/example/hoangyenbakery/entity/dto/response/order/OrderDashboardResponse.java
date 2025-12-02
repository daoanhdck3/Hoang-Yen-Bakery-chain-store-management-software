package com.example.hoangyenbakery.entity.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDashboardResponse {
    private int ordersPerDay1;
    private int ordersPerDay2;
    private int ordersPerDay3;
    private int ordersPerMonth;
    private int ordersPerWeek;
    private BigDecimal totalAmountPerDay1;
    private BigDecimal totalAmountPerDay2;
    private BigDecimal totalAmountPerDay3;
    private BigDecimal totalAmountPerMonth;
    private BigDecimal totalAmountPerWeek;
    private List<OrderHourStats> orderHourStatsList;
    private double averagePeakHourOfWeek;
}
