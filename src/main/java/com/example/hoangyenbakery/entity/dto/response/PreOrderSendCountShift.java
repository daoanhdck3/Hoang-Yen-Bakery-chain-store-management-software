package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class PreOrderSendCountShift {
    private String branchName;
    private LocalDate createdDate;
    private String shift;
    private String status;
    private int totalOrders;
    private int totalQuantity;
    private BigDecimal totalAmount;
    private List<Long> preorderDetailIds;
}

