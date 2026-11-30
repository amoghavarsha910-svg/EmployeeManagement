package com.example.employee_management.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employee")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "empno", nullable = false)
    private Integer empNo;

    @NotBlank
    @Size(max = 100)
    @Column(name = "emp_name", nullable = false, length = 100)
    private String empName;

    @NotNull
    @PastOrPresent
    // Match the existing MySQL column exactly and avoid physical naming strategy rewrites.
    @Column(name = "doj", nullable = false)
    private LocalDate doj;

    @NotBlank
    @Size(max = 10)
    @Column(name = "gender", nullable = false, length = 10)
    private String gender;

    @NotNull
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "bsalary", nullable = false, precision = 10, scale = 2)
    private BigDecimal bsalary;

    public Employee() { }

    public Employee(Integer empNo, String empName, LocalDate doj, String gender, BigDecimal bsalary) {
        this.empNo = empNo;
        this.empName = empName;
        this.doj = doj;
        this.gender = gender;
        this.bsalary = bsalary;
    }

    public Integer getEmpNo() { return empNo; }
    public void setEmpNo(Integer empNo) { this.empNo = empNo; }
    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }
    public LocalDate getDoj() { return doj; }
    public void setDoj(LocalDate doj) { this.doj = doj; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public BigDecimal getBsalary() { return bsalary; }
    public void setBsalary(BigDecimal bsalary) { this.bsalary = bsalary; }
}
