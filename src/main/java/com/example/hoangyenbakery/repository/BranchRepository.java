package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByStatus(String status);

    Optional<Branch> findByBranchId(Long branchId);
    Optional<Branch> findByBranchIdAndIsDeletedFalse(Long branchId);

    Page<Branch> findAllByIsDeletedFalse(Pageable pageable);
    Optional<Branch> findByBranchNameAndIsDeletedFalse(String branchName);
}
