package com.example.hoangyenbakery.matrix;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ApprovalRequestStatus;
import com.example.hoangyenbakery.entity.enums.ApproveRequestDetailStatus;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.UserService;
import com.example.hoangyenbakery.utils.GeneralService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApproveMatrixServiceImpl implements ApproveMatrixService {
    @Autowired
    private ApplicationsRepository applicationsRepository;
    @Autowired
    private ApprovalRequestRepository approvalRequestRepository;
    @Autowired
    private ApprovalLevelRepository approvalLevelRepository;
    @Autowired
    private ApprovalMatrixRepository approvalMatrixRepository;
    @Autowired
    private ApprovalRequestDetailRepository approvalRequestDetailRepository;
    @Autowired
    private GeneralService generalService;
    @Autowired ApprovalHandlerFactory approvalHandlerFactory;

    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public void createRequest(Applications applications, ModuleCode moduleCode) {
        Long userId = generalService.getCurrentUser().getId();
        applicationsRepository.save(applications);

        ApprovalRequest approvalRequest = ApprovalRequest.builder()
                .moduleId(ModuleCode.toLong(moduleCode.name()))
                .recordId(applications.getId())
                .requesterId(userId)
                .status(ApprovalRequestStatus.PENDING.toString())
                .createdAt(LocalDateTime.now())
                .build();

        approvalRequestRepository.save(approvalRequest);

        //lấy cấp duyệt đầu
        Long moduleId = approvalRequest.getModuleId();
        ApprovalLevel firstLevel = approvalLevelRepository
                .findApprovalLevelsByModuleIdAndLevelOrder(moduleId, 1)
                .orElseThrow(() -> new NotFound("No approval level found for module " + moduleId));

        //lấy ra những người duyệt thuộc cấp đó
        List<ApprovalMatrix> approvers = approvalMatrixRepository
                .findApprovalMatrixByModuleIdAndCanApproveAndLevelId(moduleId,true, firstLevel.getLevelId());

        //tạo approve chi tết
        for (ApprovalMatrix approver : approvers) {
            ApprovalRequestDetail detail = ApprovalRequestDetail.builder()
                    .requestId(approvalRequest.getRequestId())
                    .levelId(firstLevel.getLevelId())
                    .approverId(approver.getUserId())
                    .action(null)
                    .build();
            approvalRequestDetailRepository.save(detail);
        }
    }

    @Transactional
    @Override
    public void approveRequest(Long requestId, String comment) {
        Long approverId = generalService.getCurrentUser().getId();
        ApprovalRequestDetail detail = approvalRequestDetailRepository
                .findByRequestIdAndApproverIdAndActionIsNull(requestId, approverId)
                .orElseThrow(() -> new NotFound("Không tìm thấy yêu cầu cần duyệt cho user này!"));

        detail.setAction(ApproveRequestDetailStatus.APPROVED.toString());
        detail.setComment(comment);
        detail.setActionDate(LocalDateTime.now());
        approvalRequestDetailRepository.save(detail);

        List<ApprovalRequestDetail> sameLevel = approvalRequestDetailRepository
                .findByRequestIdAndLevelId(detail.getRequestId(), detail.getLevelId());
        for (ApprovalRequestDetail d : sameLevel) {
            if (d.getAction() == null && !d.getApproverId().equals(approverId)) {
                d.setAction(ApproveRequestDetailStatus.SKIPPED.toString());
                d.setActionDate(LocalDateTime.now());
                approvalRequestDetailRepository.save(d);
            }
        }

        ApprovalRequest request = approvalRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFound("Không tìm thấy request!"));
        request.setStatus(ApprovalRequestStatus.APPROVED.toString());
        approvalRequestRepository.save(request);

        ApprovalActionHandler handler = approvalHandlerFactory.getHandler(ApprovalBeanName.valueOf(request.getBeanName()));
        if (handler != null) {
            handler.onApproved(request.getRecordId());
        }
    }

    @Transactional
    @Override
    public void rejectRequest(Long requestId, String comment) {
        Long approverId = generalService.getCurrentUser().getId();
        ApprovalRequestDetail detail = approvalRequestDetailRepository
                .findByRequestIdAndApproverIdAndActionIsNull(requestId, approverId)
                .orElseThrow(() -> new NotFound("Không tìm thấy yêu cầu cần duyệt cho user này!"));

        detail.setAction(ApproveRequestDetailStatus.REJECTED.toString());
        detail.setComment(comment);
        detail.setActionDate(LocalDateTime.now());
        approvalRequestDetailRepository.save(detail);

        List<ApprovalRequestDetail> sameLevel = approvalRequestDetailRepository
                .findByRequestIdAndLevelId(detail.getRequestId(), detail.getLevelId());
        for (ApprovalRequestDetail d : sameLevel) {
            if (d.getAction() == null && !d.getApproverId().equals(approverId)) {
                d.setAction(ApproveRequestDetailStatus.SKIPPED.toString());
                d.setActionDate(LocalDateTime.now());
                approvalRequestDetailRepository.save(d);
            }
        }

        ApprovalRequest request = approvalRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFound("Không tìm thấy request!"));
        request.setStatus(ApprovalRequestStatus.REJECTED.toString());
        approvalRequestRepository.save(request);

        ApprovalActionHandler handler = approvalHandlerFactory.getHandler(ApprovalBeanName.valueOf(request.getBeanName()));
        if (handler != null) {
            handler.onRejected(request.getRecordId());
        }
    }

    @Override
    public boolean checkApplicationApprove(Long applicationId) {
        Applications applications = applicationsRepository.findById(applicationId).orElseThrow(() -> new NotFound("Application Not Found"));
        ApprovalRequest approvalRequest = approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));;
        ApprovalRequestDetail checkApprove = approvalRequestDetailRepository.findByRequestIdAndAction(approvalRequest.getRequestId(),ApproveRequestDetailStatus.APPROVED.toString())
                .orElse(null);

        if (checkApprove != null) return true;
        else return false;
    }

    @Override
    public ApprovalRequestDetail getApprovalRequestDetail(Long applicationId) {
        ApprovalRequest approvalRequest = approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));;
        return approvalRequestDetailRepository.findByRequestIdAndAction(approvalRequest.getRequestId(),ApproveRequestDetailStatus.APPROVED.toString())
                .orElseThrow(() -> new NotFound("Not found approval request"));
    }

    @Override
    public ApprovalRequest getApprovalRequest(Long applicationId) {
        return approvalRequestRepository.findByRecordId(applicationId)
                .orElseThrow(() -> new NotFound("Not found approval request"));
    }

}
