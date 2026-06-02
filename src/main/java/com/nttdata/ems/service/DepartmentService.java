package com.nttdata.ems.service;

import com.nttdata.ems.dto.DepartmentRequestDto;
import com.nttdata.ems.dto.DepartmentResponseDto;

import java.util.List;

public interface DepartmentService {
    DepartmentResponseDto createDepartment(DepartmentRequestDto requestDto);
    DepartmentResponseDto getDepartmentById(Long id);
    DepartmentResponseDto getDepartmentByCode(String code);
    List<DepartmentResponseDto> getAllDepartments();
    DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto requestDto);
    void deleteDepartment(Long id);
}
