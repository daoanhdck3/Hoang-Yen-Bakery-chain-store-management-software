package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.request.shift.CreateShiftRequest;
import com.example.hoangyenbakery.entity.dto.request.shift.UpdateShiftRequest;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/shift")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    @PostMapping("/create-multiple")
    public ResponseEntity<?> createMultipleShifts(@RequestBody List<CreateShiftRequest> requests) {
        ServiceResult<?> result = shiftService.createMultipleShifts(requests);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
    }

    @PostMapping("/update-multiple")
    public ResponseEntity<?> updateMultipleShifts(@RequestBody List<UpdateShiftRequest> requests) {
        ServiceResult<?> result = shiftService.updateMultipleShifts(requests);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(result.getData(), result.getMessage()));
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
}
