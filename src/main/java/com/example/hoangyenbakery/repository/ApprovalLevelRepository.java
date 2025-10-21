package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApprovalLevelRepository extends JpaRepository<ApprovalLevel, Long> {
}
