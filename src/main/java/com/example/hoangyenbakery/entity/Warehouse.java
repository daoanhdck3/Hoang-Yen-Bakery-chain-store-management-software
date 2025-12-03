package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse",
        indexes = @Index(name = "idx_warehouse_code_current", columnList = "warehouse_code, is_current"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long warehouseId;

    @Column(name = "warehouse_code", length = 100)
    private String warehouseCode;

    @Column(name = "warehouse_name", length = 255)
    private String warehouseName;

    @Column(name = "location",length = 500)
    private String location;

    @Column(name = "warehouse_type", length = 50)
    private String warehouseType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate = LocalDate.of(9999, 12, 31);

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = true;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "quantity", precision = 10, scale = 2, nullable = false)
    private BigDecimal quantity;

    @Column(name = "min_stock", precision = 15, scale = 2)
    private BigDecimal minStockLevel = BigDecimal.ZERO;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "created_by", length = 200)
    private String createdBy;

    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;

    @Column(name = "modified_by", length = 200)
    private String modifiedBy;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}
