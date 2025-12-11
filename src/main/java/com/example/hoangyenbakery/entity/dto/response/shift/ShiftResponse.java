package com.example.hoangyenbakery.entity.dto.response.shift;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShiftResponse {
    private Long shiftId;
    private String shiftName;
    private Long employeeId;
    private String employeeName;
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
    private String createdBy;
    private LocalDateTime createdAt;
    private String modifiedBy;
    private LocalDateTime updatedAt;
    private Boolean isDeleted;
}
