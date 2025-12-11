package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "shifts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shift_id")
    private Long shiftId;

    @Column(name = "shift_name")
    private String shiftName;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate = LocalDate.now();

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "start_time_real")
    private LocalDateTime startTimeReal;

    @Column(name = "end_time_real")
    private LocalDateTime endTimeReal;

    @Column(name = "total_cash", precision = 15, scale = 2)
    private BigDecimal totalCash = BigDecimal.ZERO;

    @Column(name = "total_transfer", precision = 15, scale = 2)
    private BigDecimal totalTransfer = BigDecimal.ZERO;

    @Column(name = "total_other", precision = 15, scale = 2)
    private BigDecimal totalOther = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "total_cash_real", precision = 15, scale = 2)
    private BigDecimal totalCashReal = BigDecimal.ZERO;

    @Column(name = "total_orders")
    private Integer totalOrders = 0;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "status", length = 50)
    private String status = "NOT_STARTED";

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "modified_by")
    private String modifiedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
}
