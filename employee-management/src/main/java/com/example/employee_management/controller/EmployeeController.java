package com.example.employee_management.controller;

import com.example.employee_management.dto.EmployeeDTO;
import com.example.employee_management.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@RestController
@Validated
@RequestMapping("/api/v1/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDTO create(@Valid @RequestBody EmployeeDTO employee) {
        return service.create(employee);
    }

    @GetMapping
    public List<EmployeeDTO> findAll() { return safeList(service.findAll()); }

    @GetMapping("/{empNo}")
    public EmployeeDTO findById(@PathVariable Integer empNo) { return service.findById(empNo); }

    @PutMapping("/{empNo}")
    public EmployeeDTO update(@PathVariable Integer empNo, @Valid @RequestBody EmployeeDTO employee) {
        return service.update(empNo, employee);
    }

    @DeleteMapping("/{empNo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer empNo) { service.delete(empNo); }

    @GetMapping("/reports/prefix")
    public List<EmployeeDTO> byPrefix(@RequestParam @NotBlank(message = "letter is required") String letter) {
        return safeList(service.findByPrefix(letter));
    }

    @GetMapping("/reports/experience")
    public List<EmployeeDTO> byExperience(@RequestParam @Min(value = 0, message = "years must be zero or greater") int years) {
        return safeList(service.findByExperience(years));
    }

    @GetMapping("/reports/salary")
    public List<EmployeeDTO> bySalary(@RequestParam @DecimalMin(value = "0.00", message = "minSalary must be zero or greater") BigDecimal minSalary) {
        return safeList(service.findByMinimumSalary(minSalary));
    }

    private static List<EmployeeDTO> safeList(List<EmployeeDTO> employees) {
        return employees == null ? List.of() : employees.stream().filter(Objects::nonNull).toList();
    }
}
