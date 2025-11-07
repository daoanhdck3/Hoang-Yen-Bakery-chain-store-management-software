package com.example.hoangyenbakery.matrix;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.enums.ModuleCode;

public interface ApproveMatrixService {
    void createRequest(Applications applications, ModuleCode moduleCode);
    void approveRequest(Long requestId, String comment);
    void rejectRequest(Long requestId, String comment);
    boolean checkApplicationApprove(Long applicationId);
}
