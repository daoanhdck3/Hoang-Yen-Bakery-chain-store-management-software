package com.example.hoangyenbakery.entity.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class OrderHourStats {
    private LocalDateTime orderDate;
    private Integer hourOfDay;
    private Long totalOrders;
}
