package com.example.hoangyenbakery.entity.dto.request.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerRequest {
    private String fullName;
    private String phone;
    private String email;
    private LocalDate birthday;
    private Integer loyaltyPoints;
    private String memberLevel;
}
