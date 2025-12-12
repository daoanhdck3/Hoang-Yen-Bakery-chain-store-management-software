package com.example.hoangyenbakery.entity.dto.request.shift;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateShiftRequest {
    private Long shiftId;
    private String shiftName;
    private Long employeeId;
    private Long branchId;
    private LocalDate shiftDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime startTimeReal;
    private LocalDateTime endTimeReal;
    private BigDecimal totalCash;
    private BigDecimal totalTransfer;
    private BigDecimal totalOther;
    private BigDecimal totalAmount;
    private BigDecimal totalCashReal;
    private Integer totalOrders;
    private String note;
    private String status;
}
