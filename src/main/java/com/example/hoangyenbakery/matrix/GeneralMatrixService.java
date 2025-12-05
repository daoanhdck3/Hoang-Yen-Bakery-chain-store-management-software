package com.example.hoangyenbakery.matrix;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes;
import com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixDetailRes;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.enums.ApproveRequestDetailStatus;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.ApplicationsRepository;
import com.example.hoangyenbakery.repository.ApprovalRequestDetailRepository;
import com.example.hoangyenbakery.repository.ApprovalRequestRepository;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GeneralMatrixService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApplicationsRepository applicationsRepository;
    private final ApprovalRequestDetailRepository approvalRequestDetailRepository;
    private final GeneralService generalService;
    private final ApplicationContext context;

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

    public ServiceResult<Page<ApprovalMatrixRes>> listRequestSend(int page, int size) {
        User user = generalService.getCurrentUser();

        Page<ApprovalMatrixRes> approvalRequests = approvalRequestRepository.findAllByRequesterId(user.getId(),
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return ServiceResult.success(approvalRequests,"Get ALl Request");
    }

    public ServiceResult<Page<ApprovalMatrixRes>> listRequestIncomming(int page, int size) {
        Page<ApprovalMatrixRes> approvalRequests = null;
        User user = generalService.getCurrentUser();

        Roles userRole = user.getRoles().stream().findFirst().orElseThrow(() -> new NotFound("Roles Not Found"));
        if (userRole.getName().equals("POSSTAFF")) {
            List<String> beanNames = List.of("REQUEST_EXPORT_PRODUCT");
            approvalRequests = approvalRequestRepository.findIncomingForPosStaff(beanNames,
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }else {
            List<ApprovalRequestDetail> approvalRequestDetails = approvalRequestDetailRepository.findAllByApproverId(user.getId());
            List<Long> requestIds = approvalRequestDetails.stream().map(ApprovalRequestDetail::getRequestId).collect(Collectors.toList());

             approvalRequests = approvalRequestRepository.findAllByRequestIdIn(requestIds,
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        return ServiceResult.success(approvalRequests,"Get ALl Request");
    }

    public Object getEntityObject(Long applicationId){
        Applications applications = getApplication(applicationId);
        try {
            Class<?> entityClass = Class.forName(applications.getEntityName());

            JpaRepository<?, Long> repository = findRepositoryForEntity(entityClass);

            if (repository == null) {
                throw new NotFound("Không tìm thấy repository cho entity: " + applications.getEntityName());
            }

            return repository.findById(applications.getEntityId())
                    .orElseThrow(() -> new NotFound("Không tìm thấy bản ghi " + applications.getEntityName() + " với ID: " + applications.getEntityId()));

        } catch (ClassNotFoundException e) {
            throw new NotFound("Entity class không tồn tại: " + applications.getEntityId());
        }
    }

    @SuppressWarnings("unchecked")
    private JpaRepository<?, Long> findRepositoryForEntity(Class<?> entityClass) {
        return context.getBeansOfType(JpaRepository.class).values().stream()
                .filter(repo -> {
                    try {
                        var repoClass = repo.getClass();
                        var interfaces = repoClass.getGenericInterfaces();

                        for (var type : interfaces) {
                            if (type.getTypeName().contains(entityClass.getName())) {
                                return true;
                            }
                        }
                    } catch (Exception ignored) {}
                    return false;
                })
                .map(repo -> (JpaRepository<?, Long>) repo)
                .findFirst()
                .orElse(null);
    }

    public ServiceResult<ApprovalMatrixDetailRes<?>> viewDetails(Long recordId) {
        Applications applications = getApplication(recordId);
        Object object = getEntityObject(recordId);

        ApprovalMatrixDetailRes result = ApprovalMatrixDetailRes.builder()
                .viewDetail(applications.getBeanName())
                .data(object)
                .build();

        return ServiceResult.success(result,"Get Details");
    }

    public ServiceResult<List<ApprovalMatrixRes>> searchByEntityCode(String entityCode) {
        List<ApprovalMatrixRes> matrixRes = approvalRequestRepository.findByEntityCode(entityCode);

        return ServiceResult.success(matrixRes,"Get by entity code");
    }

    public ServiceResult<List<ApprovalMatrixRes>> searchByApplicationCode(String apCode) {
        List<ApprovalMatrixRes> result = approvalRequestRepository.findByApCode(apCode);

        return ServiceResult.success(result,"Get by ap code");
    }
}
