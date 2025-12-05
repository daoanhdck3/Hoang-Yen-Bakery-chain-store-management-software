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
public class PreorderDashboardResponse {
    private Long preordersPerDay1;
    private Long preordersPerDay2;
    private Long preordersPerDay3;
    private Long preordersPerWeek;
    private Long preordersPerMonth;

    private BigDecimal totalAmountPerDay1;
    private BigDecimal totalAmountPerDay2;
    private BigDecimal totalAmountPerDay3;
    private BigDecimal totalAmountPerWeek;
    private BigDecimal totalAmountPerMonth;
}
