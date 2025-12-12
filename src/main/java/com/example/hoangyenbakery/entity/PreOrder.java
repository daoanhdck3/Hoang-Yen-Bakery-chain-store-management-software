package com.example.hoangyenbakery.entity;


import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "preorders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "preorder_id")
    private Long preorderId;

    @Column(name = "preorder_number", nullable = false, unique = true, length = 50)
    private String preorderNumber;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "delivery_time")
    private LocalTime deliveryTime;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "promotion_id")
    private Long promotionId;

    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 18, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "deposit_amount", precision = 15, scale = 2)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(name = "net_amount", precision = 18, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "deposit_status", length = 50)
    private String depositStatus = "UNPAID";

    @Column(name = "status", length = 50)
    private String status = "SCHEDULED";

    @Column(name = "paid_deposit_time")
    private LocalDateTime paidDepositTime;

    @Column(name = "paid_time")
    private LocalDateTime paidTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "ship_address")
    private String shipAddress;

    @Column(name = "ship_phone")
    private String shipPhone;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // CASH, CARD, QR, E-WALLET
}
