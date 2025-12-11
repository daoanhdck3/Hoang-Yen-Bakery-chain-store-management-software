package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Shift;
import com.example.hoangyenbakery.entity.dto.request.shift.CreateShiftRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import com.example.hoangyenbakery.repository.ShiftRepository;
import com.example.hoangyenbakery.service.ShiftService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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

//    @Override
//    @Transactional
//    public ServiceResult<?> updateMultipleShifts(List<UpdateShiftRequest> requests) {
//        if (requests == null || requests.isEmpty()) {
//            throw new ResourceNotFoundException("Requests is null or empty");
//        }
//        List<Shift> shifts = new ArrayList<>();
//
//
//    }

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
