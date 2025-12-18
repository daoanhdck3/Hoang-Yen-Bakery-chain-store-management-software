package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.dto.request.shift.AddEmployeeToShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.CloseShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.CreateShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.UpdateShiftRequest;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface ShiftService {

    ServiceResult<?> getWeeklyShifts();
    ServiceResult<?> openShift(Long shiftId);
    ServiceResult<?> closeShift(CloseShiftRequest request);
    ServiceResult<?> addEmployeeToShifts(List<AddEmployeeToShiftRequest> requests);
    ServiceResult<?> completeShift(Long shiftId);
    ServiceResult<?> createMultipleShifts(List<CreateShiftRequest> requests);
    ServiceResult<?>  createWeeklyShifts(
            Long branchId,
            LocalDate anyDateInWeek,
            String createdBy
    );

    ServiceResult<?> updateMultipleShifts(List<UpdateShiftRequest> requests);

    ServiceResult<Page<ShiftResponse>> searchShifts(
            Long employeeId,
            String shiftName,
            Long branchId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    ServiceResult<Page<ShiftResponse>> findAllShift(Pageable pageable);

    ServiceResult<ShiftResponse> getShiftById(Long shiftId);

    ServiceResult<ShiftResponse> getCurrentShift();
}