package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "production_plan_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionPlanDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_detail_id")
    private Long planDetailId;

    @SuppressWarnings("Khong dung nua nhe ")
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "requested_quantity")
    private int requestedQuantity;

    @Column(name = "rounded_quantity")
    private int roundedQuantity;

    @Column(name = "real_quantity")
    private Integer realQuantity;

    @Column(name = "note")
    private String note;

    @Column(name = "recipe_id")
    private Long recipeId;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "preorder_id")
    private Long preorderId;
}
