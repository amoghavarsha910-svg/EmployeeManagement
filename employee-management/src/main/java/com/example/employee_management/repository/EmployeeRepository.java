package com.example.employee_management.repository;

import com.example.employee_management.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findByEmpNameStartingWithIgnoreCase(String letter);
    List<Employee> findByDojBefore(LocalDate cutoffDate);
    List<Employee> findByBsalaryGreaterThanEqual(BigDecimal salary);
}
