package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.shift.AddEmployeeToShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.CloseShiftRequest;
import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import com.example.hoangyenbakery.entity.dto.response.shift.ShiftResponse;
import com.example.hoangyenbakery.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/shift")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    @GetMapping("/generate-week-shift/{branchId}")
    public ResponseEntity<?> generateWeeklyShifts(@PathVariable Long branchId) {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        ServiceResult<?> result = shiftService.createWeeklyShifts(branchId, monday, "SYSTEM");
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/get-week-shift")
    public ResponseEntity<?> getWeeklyShifts() {
        ServiceResult<?> result = shiftService.getWeeklyShifts();
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PostMapping("/open-shift/{shiftId}")
    public ResponseEntity<?> openShift(@PathVariable Long shiftId) {
        ServiceResult<?> result = shiftService.openShift(shiftId);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PostMapping("/add-employee")
    public ResponseEntity<?> openShift(@RequestBody List<AddEmployeeToShiftRequest> requests) {
        ServiceResult<?> result = shiftService.addEmployeeToShifts(requests);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PostMapping("/close-shift")
    public ResponseEntity<?> closeShift(@RequestBody CloseShiftRequest requests) {
        ServiceResult<?> result = shiftService.closeShift(requests);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @PostMapping("/complete-shift/{shiftId}")
    public ResponseEntity<?> completeShift(@PathVariable Long shiftId) {
        ServiceResult<?> result = shiftService.completeShift(shiftId);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping
    public ResponseEntity<?> getAllShifts(@PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
                                              Pageable pageable) {
        ServiceResult<Page<ShiftResponse>> result = shiftService.findAllShift(pageable);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchShifts(
            @RequestParam(value = "employeeId", required = false) Long employeeId,
            @RequestParam(value = "shiftName", required = false) String shiftName,
            @RequestParam(value = "branchId", required = false) Long branchId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        ServiceResult<Page<ShiftResponse>> result = shiftService.searchShifts(
                employeeId,
                shiftName,
                branchId,
                startDate,
                endDate,
                pageable);
        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/{shiftId}")
    public ResponseEntity<?> getShiftById(@PathVariable Long shiftId) {
        ServiceResult<ShiftResponse> result = shiftService.getShiftById(shiftId);

        if(result.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(result.getData(), result.getMessage()));
        }
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.fail(HttpStatus.BAD_REQUEST, result.getMessage()));
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentShift() {
        ServiceResult<?> result = shiftService.getCurrentShift();
        return ResponseEntity.ok(ApiResponse.success(result.getData(), result.getMessage()));
    }
}
