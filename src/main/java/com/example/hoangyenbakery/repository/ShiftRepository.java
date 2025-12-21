package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Shift;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {

    Optional<Shift> findAllByShiftIdAndIsDeletedFalse(Long id);

    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse(
                    s.shiftId,
                    s.shiftName,
                    s.employeeId,
                    e.fullName,
                    s.branchId,
                    s.shiftDate,
                    s.startTime,
                    s.endTime,
                    s.startTimeReal,
                    s.endTimeReal,
                    s.totalCash,
                    s.totalTransfer,
                    s.totalOther,
                    s.totalAmount,
                    s.totalCashReal,
                    s.totalOrders,
                    s.note,
                    s.status,
                    s.createdBy,
                    s.createdAt,
                    s.modifiedBy,
                    s.updatedAt,
                    s.isDeleted
                )
                FROM Shift s
                LEFT JOIN Employee e ON e.employeeId = s.employeeId
    WHERE s.branchId = :branchId
      AND s.shiftDate BETWEEN :monday AND :sunday
      AND s.isDeleted = false
    ORDER BY s.shiftDate, s.startTime
""")
    List<ShiftResponse> findShiftsInWeek(
            @Param("branchId") Long branchId,
            @Param("monday") LocalDate monday,
            @Param("sunday") LocalDate sunday
    );
    @Query("""
    SELECT new com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse(
                    s.shiftId,
                    s.shiftName,
                    s.employeeId,
                    e.fullName,
                    s.branchId,
                    s.shiftDate,
                    s.startTime,
                    s.endTime,
                    s.startTimeReal,
                    s.endTimeReal,
                    s.totalCash,
                    s.totalTransfer,
                    s.totalOther,
                    s.totalAmount,
                    s.totalCashReal,
                    s.totalOrders,
                    s.note,
                    s.status,
                    s.createdBy,
                    s.createdAt,
                    s.modifiedBy,
                    s.updatedAt,
                    s.isDeleted
                )
                FROM Shift s
                JOIN Employee e ON e.employeeId = s.employeeId
    WHERE s.branchId = :branchId
      AND s.shiftDate BETWEEN :monday AND :sunday
      AND s.isDeleted = false
    ORDER BY s.shiftDate, s.startTime
""")
    List<ShiftResponse> findShiftsInWeekStaff(
            @Param("branchId") Long branchId,
            @Param("monday") LocalDate monday,
            @Param("sunday") LocalDate sunday
    );

    @Query("""
    SELECT COUNT(s) > 0 FROM Shift s
    WHERE s.branchId = :branchId
      AND s.shiftDate BETWEEN :monday AND :sunday
      AND s.isDeleted = false
""")
    boolean existsShiftInWeek(
            @Param("branchId") Long branchId,
            @Param("monday") LocalDate monday,
            @Param("sunday") LocalDate sunday
    );

    @Query("""
SELECT COUNT(s) > 0
FROM Shift s
WHERE s.branchId = :branchId
  AND s.startTimeReal IS NOT NULL
  AND s.endTimeReal IS NULL
  AND s.isDeleted = false
""")
    boolean existsOpeningShift(@Param("branchId") Long branchId);

    @Query("""
SELECT COUNT(s) > 0
FROM Shift s
WHERE s.branchId = :branchId
  AND s.shiftId <> :shiftId
  AND s.startTimeReal IS NOT NULL
  AND s.endTimeReal IS NULL
  AND (:startTime < s.endTime OR s.endTime IS NULL)
  AND s.isDeleted = false
""")
    boolean existsOverlappingOpeningShift(
            @Param("branchId") Long branchId,
            @Param("shiftId") Long shiftId,
            @Param("startTime") LocalDateTime startTime
    );


    @Query("""
                SELECT new com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse(
                    s.shiftId,
                    s.shiftName,
                    s.employeeId,
                    e.fullName,
                    s.branchId,
                    s.shiftDate,
                    s.startTime,
                    s.endTime,
                    s.startTimeReal,
                    s.endTimeReal,
                    s.totalCash,
                    s.totalTransfer,
                    s.totalOther,
                    s.totalAmount,
                    s.totalCashReal,
                    s.totalOrders,
                    s.note,
                    s.status,
                    s.createdBy,
                    s.createdAt,
                    s.modifiedBy,
                    s.updatedAt,
                    s.isDeleted
                )
                FROM Shift s
                JOIN Employee e ON e.employeeId = s.employeeId
                WHERE (:employeeId IS NULL OR s.employeeId = :employeeId)
                  AND (:shiftName IS NULL OR s.shiftName LIKE %:shiftName%)
                  AND (:branchId IS NULL OR s.branchId = :branchId)
                  AND (:startDate IS NULL OR s.shiftDate >= :startDate)
                  AND (:endDate IS NULL OR s.shiftDate <= :endDate)
                  AND s.isDeleted = FALSE
                ORDER BY s.startTime DESC
            """)
    Page<ShiftResponse> searchShifts(
            Long employeeId,
            String shiftName,
            Long branchId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    @Query("""
                SELECT new com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse(
                    s.shiftId,
                    s.shiftName,
                    s.employeeId,
                    e.fullName,
                    s.branchId,
                    s.shiftDate,
                    s.startTime,
                    s.endTime,
                    s.startTimeReal,
                    s.endTimeReal,
                    s.totalCash,
                    s.totalTransfer,
                    s.totalOther,
                    s.totalAmount,
                    s.totalCashReal,
                    s.totalOrders,
                    s.note,
                    s.status,
                    s.createdBy,
                    s.createdAt,
                    s.modifiedBy,
                    s.updatedAt,
                    s.isDeleted
                )
                FROM Shift s
                JOIN Employee e ON e.employeeId = s.employeeId
                ORDER BY s.createdAt DESC
            """)
    Page<ShiftResponse> findAllShift(Pageable pageable);

    @Query("""
                SELECT new com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse(
                    s.shiftId,
                    s.shiftName,
                    s.employeeId,
                    e.fullName,
                    s.branchId,
                    s.shiftDate,
                    s.startTime,
                    s.endTime,
                    s.startTimeReal,
                    s.endTimeReal,
                    s.totalCash,
                    s.totalTransfer,
                    s.totalOther,
                    s.totalAmount,
                    s.totalCashReal,
                    s.totalOrders,
                    s.note,
                    s.status,
                    s.createdBy,
                    s.createdAt,
                    s.modifiedBy,
                    s.updatedAt,
                    s.isDeleted
                )
                FROM Shift s
                JOIN Employee e ON e.employeeId = s.employeeId
                WHERE s.shiftId = :shiftId
            """)
    Optional<ShiftResponse> getShiftById(Long shiftId);


    @Query("""
            SELECT s FROM Shift s
            WHERE s.shiftDate = :shiftDate
              AND s.branchId = :branchId
              AND s.shiftId <> :shiftId
              AND (
                    (:startTimeReal < s.endTimeReal AND :endTimeReal > s.startTimeReal)
                  )
            """)


    List<Shift> findOverlappingShiftsReal(
            @Param("shiftDate") LocalDate shiftDate,
            @Param("startTimeReal") LocalDateTime startTimeReal,
            @Param("endTimeReal") LocalDateTime endTimeReal,
            @Param("branchId") Long branchId,
            @Param("shiftId") Long shiftId
    );

    @Query("SELECT s FROM Shift s WHERE s.branchId = :branchId AND s.status = 'OPENING'")
    Optional<Shift> findOpeningShift(@Param("branchId") Long branchId);

    Optional<Shift> findByShiftIdAndEmployeeId(Long shiftId, Long employeeId);
}
