package com.nttdata.ems.mapper;

import com.nttdata.ems.dto.EmployeeRequestDto;
import com.nttdata.ems.dto.EmployeeResponseDto;
import com.nttdata.ems.model.Employee;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        return Employee.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .phoneNumber(requestDto.getPhoneNumber())
                .salary(requestDto.getSalary())
                .hireDate(requestDto.getHireDate())
                .build();
    }

    public EmployeeResponseDto toResponseDto(Employee employee) {
        if (employee == null) {
            return null;
        }

        Long deptId = null;
        String deptName = null;

        if (employee.getDepartment() != null) {
            deptId = employee.getDepartment().getId();
            deptName = employee.getDepartment().getName();
        }

        return EmployeeResponseDto.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .salary(employee.getSalary())
                .hireDate(employee.getHireDate())
                .departmentId(deptId)
                .departmentName(deptName)
                .build();
    }

    public List<EmployeeResponseDto> toResponseDtoList(List<Employee> employees) {
        if (employees == null) {
            return Collections.emptyList();
        }
        return employees.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public void updateEntityFromDto(EmployeeRequestDto requestDto, Employee employee) {
        if (requestDto == null || employee == null) {
            return;
        }
        employee.setFirstName(requestDto.getFirstName());
        employee.setLastName(requestDto.getLastName());
        employee.setEmail(requestDto.getEmail());
        employee.setPhoneNumber(requestDto.getPhoneNumber());
        employee.setSalary(requestDto.getSalary());
        employee.setHireDate(requestDto.getHireDate());
    }
}
