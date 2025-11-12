package com.example.hoangyenbakery.entity.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ApprovalMatrixRes {
    private String applicationCode;
    private String entityCode;
    private Long requestId;
    private String status;
    private LocalDateTime createdAt;
    private String title;
}
