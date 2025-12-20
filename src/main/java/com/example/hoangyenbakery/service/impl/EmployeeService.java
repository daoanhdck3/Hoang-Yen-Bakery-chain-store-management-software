package com.example.hoangyenbakery.service.impl;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.response.employee.EmployeeShortResponse;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import com.example.hoangyenbakery.utils.GeneralService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final GeneralService generalService;

    public List<EmployeeShortResponse> getEmployeesByBranch(Long requestedBranchId) {

        User currentUser = generalService.getCurrentUser();
        Long userBranchId = currentUser.getBranchId();

        if (userBranchId == null) {
            return new ArrayList<>();
        }

        List<Employee> employees = employeeRepository.findByBranchIdAndIsCurrentTrueAndIsDeletedFalse(userBranchId);

        return employees.stream()
                .map(emp -> EmployeeShortResponse.builder()
                        .employeeId(emp.getEmployeeId())
                        .employeeCode(emp.getEmployeeCode())
                        .fullName(emp.getFullName())
                        .position(emp.getPosition())
                        .build())
                .collect(Collectors.toList());
    }
}