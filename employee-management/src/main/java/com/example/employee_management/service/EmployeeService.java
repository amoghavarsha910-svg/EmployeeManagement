package com.example.employee_management.service;

import com.example.employee_management.dto.EmployeeDTO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeService {
    EmployeeDTO create(@Valid EmployeeDTO employee);
    List<EmployeeDTO> findAll();
    EmployeeDTO findById(Integer empNo);
    EmployeeDTO update(Integer empNo, @Valid EmployeeDTO employee);
    void delete(Integer empNo);
    List<EmployeeDTO> findByPrefix(String letter);
    List<EmployeeDTO> findByExperience(int years);
    List<EmployeeDTO> findByMinimumSalary(BigDecimal minSalary);
}
