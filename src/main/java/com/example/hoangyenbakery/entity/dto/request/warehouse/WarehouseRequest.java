package com.example.hoangyenbakery.entity.dto.request.warehouse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseRequest {
    private Long warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String location;
    private String warehouseType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private Long branchId;
    private Long productId;
    private BigDecimal quantity;
}
