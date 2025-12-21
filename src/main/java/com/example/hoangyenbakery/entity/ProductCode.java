package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_code")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_code_id")
    private Long productCodeId;

    @Column(name = "product_code", unique = true)
    private String productCode;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "min_value")
    private BigDecimal minValue;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "image_source", length = 255)
    private String imageSource;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "number_date")
    private Integer numberDate;
}
