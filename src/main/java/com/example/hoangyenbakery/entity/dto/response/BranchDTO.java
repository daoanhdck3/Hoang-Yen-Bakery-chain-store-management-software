package com.example.hoangyenbakery.entity.dto.response;

import com.example.hoangyenbakery.entity.Branch;
import com.example.hoangyenbakery.entity.Employee;
import com.example.hoangyenbakery.entity.Warehouse;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BranchDTO {
    private Branch branch;
    private Warehouse warehouse;
    private List<Employee> employees;
}
