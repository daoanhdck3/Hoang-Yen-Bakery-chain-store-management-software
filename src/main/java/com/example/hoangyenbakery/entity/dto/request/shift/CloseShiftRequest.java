package com.example.hoangyenbakery.entity.dto.request.shift;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloseShiftRequest {
    private Long shiftId;
    private BigDecimal totalCashReal;
    private String note;
}
