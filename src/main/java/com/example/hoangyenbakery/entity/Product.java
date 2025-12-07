package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "product",
        indexes = {
                @Index(name = "idx_product_code_current", columnList = "product_code, is_current")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_code", nullable = false, length = 100)
    private String productCode;

    @Column(name = "product_name", length = 255)
    private String productName;

    @Column(name = "product_type", length = 50)
    private String productType;

    @Column(name = "uom_default", length = 20)
    private String uomDefault;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "image_source", length = 255)
    private String imageSource;

    @Column(name = "specification", columnDefinition = "TEXT")
    private String specification;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate = LocalDate.of(9999, 12, 31);

    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = true;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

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

    @Column(name = "branch_id")
    private Long branchId;

    @Transient
    private String categoryName;

    @Column(name = "production_batch")
    private Long productionBatch;

    @Column(name = "status")
    private String status;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "product_send")
    private Long productSend;

    @Column(name = "pre_order_detail_id")
    private Long preOrderDetailId;
}