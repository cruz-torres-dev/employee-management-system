package com.nttdata.ems.service;

import com.nttdata.ems.dto.EmployeeRequestDto;
import com.nttdata.ems.dto.EmployeeResponseDto;
import org.springframework.data.domain.Page;

public interface EmployeeService {
    EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto);
    EmployeeResponseDto getEmployeeById(Long id);
    Page<EmployeeResponseDto> getAllEmployees(Long departmentId, String search, int page, int size, String sortBy, String sortDir);
    EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto requestDto);
    void deleteEmployee(Long id);
}
