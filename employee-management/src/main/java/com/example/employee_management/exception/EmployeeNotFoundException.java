package com.example.employee_management.exception;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(Integer empNo) {
        super("Employee " + empNo + " was not found");
    }
}
