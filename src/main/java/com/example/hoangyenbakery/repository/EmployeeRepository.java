package com.example.hoangyenbakery.repository;

import com.example.hoangyenbakery.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByBranchId(Long branchId);

    Employee findByUserId(Long userId);
}
