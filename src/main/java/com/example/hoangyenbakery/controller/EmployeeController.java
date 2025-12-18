package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.dto.response.ApiResponse;
import com.example.hoangyenbakery.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/by-branch/{branchId}")
    public ResponseEntity<?> getEmployeesByBranch(@PathVariable Long branchId) {
        var data = employeeService.getEmployeesByBranch(branchId);
        return ResponseEntity.ok(ApiResponse.success(data, "Get employees success"));
    }
}