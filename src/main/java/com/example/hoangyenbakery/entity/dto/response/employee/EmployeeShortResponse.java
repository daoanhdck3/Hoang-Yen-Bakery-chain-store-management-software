package com.example.hoangyenbakery.entity.dto.response.employee;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmployeeShortResponse {
    private Long employeeId;
    private String employeeCode;
    private String fullName;
    private String position;
}