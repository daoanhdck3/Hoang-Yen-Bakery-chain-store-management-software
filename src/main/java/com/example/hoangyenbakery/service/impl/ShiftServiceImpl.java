package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.Shift;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.request.shift.CreateShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.UpdateShiftRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import com.example.hoangyenbakery.exception.BadRequestException;
import com.example.hoangyenbakery.repository.*;
import com.example.hoangyenbakery.service.ShiftService;

import com.example.hoangyenbakery.utils.GeneralService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.example.hoangyenbakery.entity.enums.ShiftStatus.*;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {

    private final ShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;
    private final OrderRepository orderRepository;
    private final PreOrderRepository preOrderRepository;
    private final GeneralService generalService;
    private final PaymentTransactionRepository transactionRepository;


    @Override
    @Transactional
    public ServiceResult<?> createMultipleShifts(List<CreateShiftRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResourceNotFoundException("Requests is null or empty");
        }

        List<Shift> shifts = new ArrayList<>();

        for (CreateShiftRequest req : requests) {

            // Check employee exists
            employeeRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));

            Shift shift = new Shift();
            shift.setShiftName(req.getShiftName());
            shift.setEmployeeId(req.getEmployeeId());
            shift.setBranchId(req.getBranchId());
            shift.setShiftDate(req.getShiftDate());
            shift.setStartTime(req.getStartTime());
            shift.setEndTime(req.getEndTime());
            shift.setNote(req.getNote());
            shift.setStatus(String.valueOf(NOT_STARTED));
            shift.setIsDeleted(false);
            shift.setCreatedAt(LocalDateTime.now());

            shifts.add(shift);
        }

        shiftRepository.saveAll(shifts);

        return ServiceResult.success(true, "Tạo " + shifts.size() + " ca làm thành công");
    }

    @Override
    @Transactional
    public ServiceResult<?> updateMultipleShifts(List<UpdateShiftRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ResourceNotFoundException("Requests is null or empty");
        }

        User currentUser = generalService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId());

        List<Shift> updatedShifts = new ArrayList<>();

        for (UpdateShiftRequest req : requests) {

            Shift shift = shiftRepository.findById(req.getShiftId())
                    .orElseThrow(() -> new ResourceNotFoundException("Shift not found: " + req.getShiftId()));

            // --- Cập nhật thông tin cơ bản ---
            shift.setShiftName(req.getShiftName());
            shift.setEmployeeId(employee.getEmployeeId());
            shift.setBranchId(employee.getBranchId());
            shift.setShiftDate(req.getShiftDate());
            shift.setStartTime(req.getStartTime());
            shift.setEndTime(req.getEndTime());
            List<Shift> overlappingReal = shiftRepository.findOverlappingShiftsReal(
                    req.getShiftDate(),
                    req.getStartTimeReal(),
                    req.getEndTimeReal(),
                    employee.getBranchId(),
                    req.getShiftId()
            );
            if (!overlappingReal.isEmpty()) {
                throw new BadRequestException("Real time is overlapping another shift");
            }
            shift.setStartTimeReal(req.getStartTimeReal());
            shift.setEndTimeReal(req.getEndTimeReal());
            // --- Tính tổng tiền theo thời gian ---
            LocalDateTime start = req.getStartTimeReal();
            LocalDateTime end = req.getEndTimeReal();

            BigDecimal totalCashOrder =
                    defaultZero(orderRepository.getTotalCashOrder(currentUser.getBranchId(), start, end));

            BigDecimal totalCashPreorderDeposit =
                    defaultZero(preOrderRepository.getTotalCashPreorderDeposit(currentUser.getBranchId(), start, end));

            BigDecimal totalCashPreorderPaid =
                    defaultZero(preOrderRepository.getTotalCashPreorderPaid(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferOrder =
                    defaultZero(orderRepository.getTotalTransferOrder(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferPreorderDeposit =
                    defaultZero(preOrderRepository.getTotalTransferPreorderDeposit(currentUser.getBranchId(), start, end));

            BigDecimal totalTransferPreorderPaid =
                    defaultZero(preOrderRepository.getTotalTransferPreorderPaid(currentUser.getBranchId(), start, end));

            // --- Tổng tiền ---
            BigDecimal totalCash = totalCashOrder
                    .add(totalCashPreorderDeposit)
                    .add(totalCashPreorderPaid);

            BigDecimal totalTransfer = totalTransferOrder
                    .add(totalTransferPreorderDeposit)
                    .add(totalTransferPreorderPaid);

            shift.setTotalCash(totalCash);
            shift.setTotalTransfer(totalTransfer);

            shift.setStatus(String.valueOf(NOT_ENOUGH));

            if (req.getTotalCashReal() != null
                    && req.getTotalCashReal().compareTo(totalCash) == 0) {

                shift.setTotalCashReal(req.getTotalCashReal());
                shift.setStatus(String.valueOf(ENOUGH));
            }

            Integer totalOrders =
                    orderRepository.countByTimeRange(currentUser.getBranchId(), start, end)
                            + preOrderRepository.countByTimeRange(currentUser.getBranchId(), start, end);

            shift.setTotalOrders(totalOrders);
            shift.setNote(req.getNote());
            shift.setUpdatedAt(LocalDateTime.now());
            shift.setModifiedBy(currentUser.getUsername());

            updatedShifts.add(shift);
        }

        shiftRepository.saveAll(updatedShifts);

        return ServiceResult.success(updatedShifts,"Updated shifts successfully");
    }

    /** Tránh null pointer khi DB trả về null */
    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * Get all shifts (paged)
     */
    @Override
    public ServiceResult<Page<ShiftResponse>> findAllShift(Pageable pageable) {
        return ServiceResult.success(shiftRepository.findAllShift(pageable), "Find shift successfully");
    }

    /**
     * Search shifts with conditions
     */
    @Override
    public ServiceResult<Page<ShiftResponse>> searchShifts(Long employeeId,
                                                           String shiftName,
                                                           Long branchId,
                                                           LocalDate startDate,
                                                           LocalDate endDate,
                                                           Pageable pageable) {

        // Normalize shiftName (avoid LIKE null)
        if (shiftName != null && shiftName.trim().isEmpty()) {
            shiftName = null;
        }

        Page<ShiftResponse> shiftResponses = shiftRepository.searchShifts(
                employeeId,
                shiftName,
                branchId,
                startDate,
                endDate,
                pageable
        );

        return ServiceResult.success(shiftResponses, "Find shift successfully");
    }

    /**
     * Get 1 shift by id
     */
    @Override
    public ServiceResult<ShiftResponse> getShiftById(Long shiftId) {

        ShiftResponse shift = shiftRepository.getShiftById(shiftId).orElseThrow(null);
        if (shift == null) {
            throw new ResourceNotFoundException("Shift with id " + shiftId + " not found");
        }
        return ServiceResult.success(shift, "Find shift successfully");
    }


}
