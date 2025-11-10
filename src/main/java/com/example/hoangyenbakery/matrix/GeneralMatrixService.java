package com.example.hoangyenbakery.matrix;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.ApprovalRequest;
import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import com.example.hoangyenbakery.entity.enums.ApproveRequestDetailStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.ApplicationsRepository;
import com.example.hoangyenbakery.repository.ApprovalRequestDetailRepository;
import com.example.hoangyenbakery.repository.ApprovalRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GeneralMatrixService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApplicationsRepository applicationsRepository;
    private final ApprovalRequestDetailRepository approvalRequestDetailRepository;

    public Applications getApplication(Long applicationId){
        return applicationsRepository.findById(applicationId)
                .orElseThrow(() -> new NotFound("Application not found"));
    }

    public ApprovalRequest getApprovalRequest(Long applicationId) {
        return approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));
    }

    public boolean checkApplicationApprove(Long applicationId) {
        Applications applications = applicationsRepository.findById(applicationId).orElseThrow(() -> new NotFound("Application Not Found"));
        ApprovalRequest approvalRequest = approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));;
        ApprovalRequestDetail checkApprove = approvalRequestDetailRepository.findByRequestIdAndAction(approvalRequest.getRequestId(), ApproveRequestDetailStatus.APPROVED.toString())
                .orElse(null);

        if (checkApprove != null) return true;
        else return false;
    }

    public ApprovalRequestDetail getApprovalRequestDetail(Long applicationId) {
        ApprovalRequest approvalRequest = approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));;
        return approvalRequestDetailRepository.findByRequestIdAndAction(approvalRequest.getRequestId(),ApproveRequestDetailStatus.APPROVED.toString())
                .orElseThrow(() -> new NotFound("Not found approval request"));
    }
}
