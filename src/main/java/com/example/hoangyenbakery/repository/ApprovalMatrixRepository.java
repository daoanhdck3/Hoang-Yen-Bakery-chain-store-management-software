package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalMatrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalMatrixRepository extends JpaRepository<ApprovalMatrix, Long> {

    List<ApprovalMatrix> findApprovalMatrixByModuleIdAndCanApproveAndLevelId(Long moduleId, Boolean canApprove, Long levelId);
}
