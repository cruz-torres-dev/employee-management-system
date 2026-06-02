package com.nttdata.ems.service.impl;

import com.nttdata.ems.dto.DepartmentRequestDto;
import com.nttdata.ems.dto.DepartmentResponseDto;
import com.nttdata.ems.exception.DuplicateResourceException;
import com.nttdata.ems.exception.ResourceNotFoundException;
import com.nttdata.ems.mapper.DepartmentMapper;
import com.nttdata.ems.model.Department;
import com.nttdata.ems.repository.DepartmentRepository;
import com.nttdata.ems.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public DepartmentResponseDto createDepartment(DepartmentRequestDto requestDto) {
        if (departmentRepository.existsByName(requestDto.getName())) {
            throw new DuplicateResourceException("Department", "name", requestDto.getName());
        }
        if (departmentRepository.existsByCode(requestDto.getCode())) {
            throw new DuplicateResourceException("Department", "code", requestDto.getCode());
        }

        Department department = departmentMapper.toEntity(requestDto);
        Department savedDepartment = departmentRepository.save(department);
        return departmentMapper.toResponseDto(savedDepartment);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        return departmentMapper.toResponseDto(department);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentByCode(String code) {
        Department department = departmentRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "code", code));
        return departmentMapper.toResponseDto(department);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponseDto> getAllDepartments() {
        List<Department> departments = departmentRepository.findAll();
        return departmentMapper.toResponseDtoList(departments);
    }

    @Override
    @Transactional
    public DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto requestDto) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        // Uniqueness checks: if name/code is modified, it must not clash with existing departments
        if (!department.getName().equalsIgnoreCase(requestDto.getName()) && 
            departmentRepository.existsByName(requestDto.getName())) {
            throw new DuplicateResourceException("Department", "name", requestDto.getName());
        }
        if (!department.getCode().equalsIgnoreCase(requestDto.getCode()) && 
            departmentRepository.existsByCode(requestDto.getCode())) {
            throw new DuplicateResourceException("Department", "code", requestDto.getCode());
        }

        departmentMapper.updateEntityFromDto(requestDto, department);
        Department updatedDepartment = departmentRepository.save(department);
        return departmentMapper.toResponseDto(updatedDepartment);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        departmentRepository.delete(department);
    }
}
