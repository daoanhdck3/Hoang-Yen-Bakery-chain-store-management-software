package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fact_equipment_usage")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactEquipmentUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_id")
    private Long usageId;

    @Column(name = "date_id", nullable = false)
    private Integer dateId;

    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "usage_hours", precision = 10, scale = 2)
    private BigDecimal usageHours;

    @Column(name = "maintenance_flag")
    private Boolean maintenanceFlag = false;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_date")
    private LocalDateTime createdDate = LocalDateTime.now();
}
