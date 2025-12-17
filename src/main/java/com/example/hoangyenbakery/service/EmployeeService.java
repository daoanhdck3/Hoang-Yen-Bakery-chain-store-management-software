package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.dto.response.employee.EmployeeShortResponse;
import com.example.hoangyenbakery.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public List<EmployeeShortResponse> getEmployeesByBranch(Long branchId) {
        List<Employee> employees = employeeRepository.findByBranchIdAndIsCurrentTrueAndIsDeletedFalse(branchId);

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