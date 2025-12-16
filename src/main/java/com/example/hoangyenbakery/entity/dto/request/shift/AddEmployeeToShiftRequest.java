package com.example.hoangyenbakery.entity.dto.request.shift;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddEmployeeToShiftRequest {
    private Long shiftId;
    private Long employeeId;
    private String note;
}
