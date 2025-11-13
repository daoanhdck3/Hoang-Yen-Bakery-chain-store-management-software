package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrderDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PreOrderDetailRepository extends JpaRepository<PreOrderDetail, Long> {
    Page<PreOrderDetail> findByIsDeletedIsFalseAndStatus(String status, Pageable pageable);
}
