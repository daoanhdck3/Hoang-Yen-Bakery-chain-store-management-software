package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.PreOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PreOrderRepository extends JpaRepository<PreOrder, Long> {
    Page<PreOrder> findAllByIsDeletedIsFalseAndBranchId(Pageable pageable, Long branchId);

    Page<PreOrder> findAllByIsDeletedIsFalse(Pageable pageable);

    Optional<PreOrder> findByPreorderIdAndBranchIdAndIsDeletedIsFalse(Long preorderId, Long branchId);

    @Query(value = "SELECT nextval('preorder_seq')", nativeQuery = true)
    Long getNextPreorderSeq();

    List<PreOrder> findAllByPreorderIdIn(Collection<Long> preorderIds);

    Optional<PreOrder> findByPreorderIdAndBranchIdAndStatus(Long preorderId, Long branchId, String status);

    Page<PreOrder> findByDeliveryDate(LocalDate deliveryDate, Pageable pageable);
}
