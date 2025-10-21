package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalMatrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalMatrixRepository extends JpaRepository<ApprovalMatrix, Long> {
}
