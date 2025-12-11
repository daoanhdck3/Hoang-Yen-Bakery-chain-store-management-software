package com.example.hoangyenbakery.entity.dto.response.preorder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreOrderResponse {
    private Long preorderId;
    private String preorderNumber;
    private Long customerId;
    private String customerName;
    private Long branchId;
    private String branchName;
    private LocalDate deliveryDate;
    private LocalTime deliveryTime;
    private String note;
    private Long promotionId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount ;
    private BigDecimal depositAmount;
    private BigDecimal netAmount;
    private String depositStatus;
    private String status;
    private String shipAddress;
    private String shipPhone;
    private String paymentMethod;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isDeleted;
}
