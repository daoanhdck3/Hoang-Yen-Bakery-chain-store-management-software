package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalRequestDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalRequestDetailRepository extends JpaRepository<ApprovalRequestDetail, Long> {
}
