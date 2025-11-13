package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrderDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface PreOrderDetailRepository extends JpaRepository<PreOrderDetail, Long> {
    Page<PreOrderDetail> findByIsDeletedIsFalseAndStatusAndCreatedAtBetween(String status,Pageable pageable, LocalDateTime createdAtAfter, LocalDateTime createdAtBefore);
}
