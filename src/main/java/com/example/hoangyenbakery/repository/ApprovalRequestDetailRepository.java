package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRequestDetailRepository extends JpaRepository<ApprovalRequestDetail, Long> {
    Optional<ApprovalRequestDetail> findByRequestIdAndApproverIdAndActionIsNull(Long requestId, Long approverId);

    Optional<ApprovalRequestDetail> findByRequestIdAndAction(Long requestId, String action);
    List<ApprovalRequestDetail> findByRequestIdAndLevelId(Long requestId, Long levelId);

    List<ApprovalRequestDetail> findAllByApproverId(Long approverId);
}
