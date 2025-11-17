package com.example.hoangyenbakery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "preorder_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreOrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "preorder_detail_id")
    private Long preorderDetailId;

    @Column(name = "preorder_id", nullable = false)
    private Long preorderId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "subtotal", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal subtotal;

    @Column(name = "promotion_id")
    private Long promotionId;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "status")
    private String status;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "branch_id")
    private Long branchId;
}
