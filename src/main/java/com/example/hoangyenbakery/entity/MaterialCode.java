package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "material_code")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_code_id")
    private Long id;

    @Column(name = "material_code")
    private String materialCode;

    @Column(name = "material_name")
    private String materialName;

    @Column(name = "min_value")
    private BigDecimal minValue;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "uom")
    private String uom;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "supplier_id_default")
    private Long supplierIdDefault;

    @Column(name = "batch_recive")
    private BigDecimal batchRecive;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "image_source", length = 255)
    private String imageSource;

    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost = BigDecimal.ZERO;

    @Column(name = "supplier_name")
    private String supplierName;

    @Column(name = "category_name")
    private String categoryName;
}
