package com.example.hoangyenbakery.entity.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApprovalMatrixDetailRes<T> {
    private String entityName;
    private T data;
}
