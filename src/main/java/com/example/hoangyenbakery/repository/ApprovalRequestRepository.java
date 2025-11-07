package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {
    ApprovalRequest findByRecordId(Long recordId);
}
