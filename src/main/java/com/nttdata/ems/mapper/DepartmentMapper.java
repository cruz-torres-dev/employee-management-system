package com.nttdata.ems.mapper;

import com.nttdata.ems.dto.DepartmentRequestDto;
import com.nttdata.ems.dto.DepartmentResponseDto;
import com.nttdata.ems.model.Department;
import com.nttdata.ems.model.Employee;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DepartmentMapper {

    public Department toEntity(DepartmentRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        return Department.builder()
                .name(requestDto.getName())
                .code(requestDto.getCode())
                .description(requestDto.getDescription())
                .build();
    }

    public DepartmentResponseDto toResponseDto(Department department) {
        if (department == null) {
            return null;
        }

        int empCount = department.getEmployees() != null ? department.getEmployees().size() : 0;
        double avgSalary = 0.0;

        if (department.getEmployees() != null && !department.getEmployees().isEmpty()) {
            double rawAvg = department.getEmployees().stream()
                    .mapToDouble(Employee::getSalary)
                    .average()
                    .orElse(0.0);
            avgSalary = BigDecimal.valueOf(rawAvg)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return DepartmentResponseDto.builder()
                .id(department.getId())
                .name(department.getName())
                .code(department.getCode())
                .description(department.getDescription())
                .employeeCount(empCount)
                .averageSalary(avgSalary)
                .build();
    }

    public List<DepartmentResponseDto> toResponseDtoList(List<Department> departments) {
        if (departments == null) {
            return Collections.emptyList();
        }
        return departments.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public void updateEntityFromDto(DepartmentRequestDto requestDto, Department department) {
        if (requestDto == null || department == null) {
            return;
        }
        department.setName(requestDto.getName());
        department.setCode(requestDto.getCode());
        department.setDescription(requestDto.getDescription());
    }
}
