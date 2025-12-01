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
import java.util.ArrayList;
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
    public void createRequest(Applications applications, ModuleCode moduleCode, ApprovalBeanName beanName) {
        Long userId = generalService.getCurrentUser().getId();
        applicationsRepository.save(applications);

        ApprovalRequest approvalRequest = ApprovalRequest.builder()
                .moduleId(ModuleCode.toLong(moduleCode.name()))
                .recordId(applications.getId())
                .requesterId(userId)
                .status(ApprovalRequestStatus.PENDING.toString())
                .createdAt(LocalDateTime.now())
                .beanName(beanName.toString())
                .title(beanName.getDescription())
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
        List<ApprovalRequestDetail> listSave = new ArrayList<>();
        for (ApprovalMatrix approver : approvers) {
            ApprovalRequestDetail detail = ApprovalRequestDetail.builder()
                    .requestId(approvalRequest.getRequestId())
                    .levelId(firstLevel.getLevelId())
                    .approverId(approver.getUserId())
                    .action(null)
                    .build();

            listSave.add(detail);
        }
        approvalRequestDetailRepository.saveAll(listSave);
    }

    @Transactional
    public void approveRequest(Long requestId, String comment) {
        Long approverId = generalService.getCurrentUser().getId();

        // 1. Lấy detail cần duyệt
        ApprovalRequestDetail detail = approvalRequestDetailRepository
                .findByRequestIdAndApproverIdAndActionIsNull(requestId, approverId)
                .orElseThrow(() -> new NotFound("Không tìm thấy yêu cầu cần duyệt cho user này!"));

        detail.setAction(ApproveRequestDetailStatus.APPROVED.toString());
        detail.setComment(comment);
        detail.setActionDate(LocalDateTime.now());
        approvalRequestDetailRepository.save(detail);

        // Skip cùng cấp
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
                .orElseThrow(() -> new NotFound("not found approval request"));
        Long moduleId = request.getModuleId();

        ApprovalLevel current = approvalLevelRepository
                .findById(detail.getLevelId())
                .orElseThrow();

        int currentOrder = current.getLevelOrder();

        //  Kiểm tra level tiếp theo
        ApprovalLevel nextLevel = approvalLevelRepository
                .findApprovalLevelsByModuleIdAndLevelOrder(moduleId, currentOrder + 1)
                .orElse(null);

        // CASE 1: Module chỉ có 1 level => duyệt final
        if (currentOrder == 1 && nextLevel == null) {
            request.setStatus(ApprovalRequestStatus.APPROVED.toString());
            approvalRequestRepository.save(request);

            // trigger
            ApprovalActionHandler handler =
                    approvalHandlerFactory.getHandler(ApprovalBeanName.valueOf(request.getBeanName()));
            if (handler != null) handler.onApproved(request.getRecordId());
            return;
        }

        // CASE 2: Đây là level 1 và có level 2 → chuyển sang người nhận sửa
        if (currentOrder == 1 && nextLevel != null) {
            request.setStatus(ApprovalRequestStatus.WAITING_RECEIVER_EDIT.toString());
            approvalRequestRepository.save(request);
            createRequestDetail(requestId,moduleId,nextLevel);
            return;
        }

        // ✔ CASE 3: Duyệt cấp 2 trở đi → duyệt final
        if (nextLevel == null) {
            request.setStatus(ApprovalRequestStatus.APPROVED.toString());
            approvalRequestRepository.save(request);

            // trigger
            ApprovalActionHandler handler =
                    approvalHandlerFactory.getHandler(ApprovalBeanName.valueOf(request.getBeanName()));
            if (handler != null) handler.onApproved(request.getRecordId());
            return;
        }

        //  CASE 4: Có level tiếp theo
        request.setStatus(ApprovalRequestStatus.RESUBMITTED.toString());
        approvalRequestRepository.save(request);

        createRequestDetail(requestId,moduleId,nextLevel);
    }

    @Transactional
    protected void createRequestDetail(Long requestId, Long moduleId, ApprovalLevel nextLevel) {
        List<ApprovalMatrix> nextApprovers =
                approvalMatrixRepository.findApprovalMatrixByModuleIdAndCanApproveAndLevelId(
                        moduleId, true, nextLevel.getLevelId());

        List<ApprovalRequestDetail> listSave = new ArrayList<>();
        for (ApprovalMatrix approver : nextApprovers) {
            listSave.add(ApprovalRequestDetail.builder()
                    .requestId(requestId)
                    .levelId(nextLevel.getLevelId())
                    .approverId(approver.getUserId())
                    .action(null)
                    .build());
        }

        approvalRequestDetailRepository.saveAll(listSave);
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

    @Transactional
    public void receiverResubmit(Long requestId) {
        ApprovalRequest request = approvalRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFound("Không tìm thấy request!"));

        // Chỉ cho gửi lại nếu đang chờ sửa
        if (!request.getStatus().equals(ApprovalRequestStatus.WAITING_RECEIVER_EDIT.toString())) {
            throw new RuntimeException("Không trong trạng thái chờ người nhận sửa");
        }

        // Gửi lại
        request.setStatus(ApprovalRequestStatus.RESUBMITTED.toString());
        approvalRequestRepository.save(request);

        Long moduleId = request.getModuleId();

        // Tìm level 2
        ApprovalLevel level2 = approvalLevelRepository
                .findApprovalLevelsByModuleIdAndLevelOrder(moduleId, 2)
                .orElseThrow();

        // Tạo detail cho cấp 2
        List<ApprovalMatrix> approvers = approvalMatrixRepository
                .findApprovalMatrixByModuleIdAndCanApproveAndLevelId(
                        moduleId, true, level2.getLevelId());

        List<ApprovalRequestDetail> listDetails = new ArrayList<>();
        for (ApprovalMatrix ap : approvers) {
            listDetails.add(ApprovalRequestDetail.builder()
                    .requestId(requestId)
                    .levelId(level2.getLevelId())
                    .approverId(ap.getUserId())
                    .action(null)
                    .build());
        }
        approvalRequestDetailRepository.saveAll(listDetails);
    }

}
