package com.example.hoangyenbakery.entity.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDashboardFilterResponse {
    private BigDecimal totalOrderAmount;
    private BigDecimal totalPreorderAmount;
    private BigDecimal totalAmount;
    private Integer totalOrderCount;
    private Integer totalPreorderCount;
    private Integer totalCount;
}
