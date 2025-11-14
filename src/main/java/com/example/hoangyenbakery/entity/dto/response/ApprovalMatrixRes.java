package com.example.hoangyenbakery.entity.dto.response;

import com.example.hoangyenbakery.entity.ApprovalMatrix;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApprovalMatrixRes {
    private String searchBy;
    private String applicationCode;
    private String entityCode;
    private Long requestId;
    private String status;
    private LocalDateTime createdAt;
    private String title;

    public ApprovalMatrixRes(ApprovalMatrix approvalMatrix) {}

    public ApprovalMatrixRes(String applicationCode, String entityCode, Long requestId, String status, LocalDateTime createdAt, String title) {
        this.applicationCode = applicationCode;
        this.entityCode = entityCode;
        this.requestId = requestId;
        this.status = status;
        this.createdAt = createdAt;
        this.title = title;
    }
    public ApprovalMatrixRes(String applicationCode, String entityCode, Long requestId, String status, LocalDateTime createdAt, String title, String searchBy) {
        this.applicationCode = applicationCode;
        this.entityCode = entityCode;
        this.requestId = requestId;
        this.status = status;
        this.createdAt = createdAt;
        this.title = title;
        this.searchBy = searchBy;
    }

}
