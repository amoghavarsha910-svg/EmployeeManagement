package com.example.employee_management.service;

import com.example.employee_management.dto.EmployeeDTO;
import com.example.employee_management.entity.Employee;
import com.example.employee_management.exception.EmployeeNotFoundException;
import com.example.employee_management.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Validated
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public EmployeeDTO create(EmployeeDTO employee) {
        requireEmployee(employee);
        Employee entity = toEntity(employee);
        entity.setEmpNo(null);
        return toDto(repository.save(entity));
    }

    @Override
    public List<EmployeeDTO> findAll() {
        return toDtos(repository.findAll());
    }

    @Override
    public EmployeeDTO findById(Integer empNo) {
        return toDto(getEmployee(empNo));
    }

    @Override
    public EmployeeDTO update(Integer empNo, EmployeeDTO employee) {
        requireEmployee(employee);
        Employee existing = getEmployee(empNo);
        existing.setEmpName(employee.getEmpName());
        existing.setDoj(employee.getDoj());
        existing.setGender(employee.getGender());
        existing.setBsalary(employee.getBsalary());
        return toDto(repository.save(existing));
    }

    @Override
    public void delete(Integer empNo) {
        repository.delete(getEmployee(empNo));
    }

    @Override
    public List<EmployeeDTO> findByPrefix(String letter) {
        if (letter == null || letter.isBlank()) {
            return List.of();
        }
        return toDtos(repository.findByEmpNameStartingWithIgnoreCase(letter.trim()));
    }

    @Override
    public List<EmployeeDTO> findByExperience(int years) {
        if (years < 0) {
            throw new IllegalArgumentException("years must be zero or greater");
        }
        LocalDate cutoffDate = LocalDate.now().minusYears(years);
        return toDtos(repository.findByDojBefore(cutoffDate));
    }

    @Override
    public List<EmployeeDTO> findByMinimumSalary(BigDecimal minSalary) {
        if (minSalary == null) {
            return List.of();
        }
        return toDtos(repository.findByBsalaryGreaterThanEqual(minSalary));
    }

    private Employee getEmployee(Integer empNo) {
        Optional<Employee> result = repository.findById(empNo);
        if (result == null || result.isEmpty() || result.orElse(null) == null) {
            throw new EmployeeNotFoundException(empNo);
        }
        return result.orElseThrow();
    }

    private static Employee toEntity(EmployeeDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Employee(dto.getEmpNo(), dto.getEmpName(), dto.getDoj(), dto.getGender(), dto.getBsalary());
    }

    private static EmployeeDTO toDto(Employee employee) {
        if (employee == null) {
            return null;
        }
        return new EmployeeDTO(employee.getEmpNo(), employee.getEmpName(), employee.getDoj(),
                employee.getGender(), employee.getBsalary());
    }

    private static List<EmployeeDTO> toDtos(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return List.of();
        }
        return employees.stream()
                .filter(Objects::nonNull)
                .map(EmployeeServiceImpl::toDto)
                .filter(Objects::nonNull)
                .toList();
    }

    private static void requireEmployee(EmployeeDTO employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee data is required");
        }
    }
}
