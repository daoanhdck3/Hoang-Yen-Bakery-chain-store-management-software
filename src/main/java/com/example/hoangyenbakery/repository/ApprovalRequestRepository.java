package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.ApprovalRequest;
import com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {
    Optional<ApprovalRequest> findByRecordId(Long recordId);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes(
                ap.id, ap.applicationCode,ap.entityCode, a.requestId,a.status,a.createdAt,a.title
        ) from ApprovalRequest a join Applications ap on a.recordId = ap.id
        where a.requesterId = :requesterId
        """)
    Page<ApprovalMatrixRes> findAllByRequesterId(@Param("requesterId") Long requesterId, Pageable pageable);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes(
                ap.id, ap.applicationCode,ap.entityCode, a.requestId,a.status,a.createdAt,a.title
        ) from ApprovalRequest a join Applications ap on a.recordId = ap.id
        where a.requestId in :requestIds
        """)
    Page<ApprovalMatrixRes> findAllByRequestIdIn(@Param("requestIds") List<Long> requestIds, Pageable pageable);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes(
               ap.id, ap.applicationCode,ap.entityCode, a.requestId,a.status,a.createdAt,a.title,'searchByEntityCode'
        )from ApprovalRequest a join Applications ap on a.recordId = ap.id
            where ap.entityCode = :entityCode
    """)
    List<ApprovalMatrixRes> findByEntityCode(@Param("entityCode") String entityCode);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes(
               ap.id, ap.applicationCode,ap.entityCode, a.requestId,a.status,a.createdAt,a.title,'searchByApCode'
        )from ApprovalRequest a join Applications ap on a.recordId = ap.id
            where ap.applicationCode = :apCode
    """)
    List<ApprovalMatrixRes> findByApCode(@Param("apCode") String apCode);

    @Query("""
        select new com.example.hoangyenbakery.entity.dto.response.ApprovalMatrixRes(
                ap.id, ap.applicationCode,ap.entityCode, a.requestId,a.status,a.createdAt,a.title
        ) from ApprovalRequest a join Applications ap on a.recordId = ap.id
        where ap.beanName in :beanNames and a.status = 'APPROVED'
    """)
    Page<ApprovalMatrixRes> findIncomingForPosStaff(@Param("beanNames") List<String> beanNames, Pageable pageable);
}
