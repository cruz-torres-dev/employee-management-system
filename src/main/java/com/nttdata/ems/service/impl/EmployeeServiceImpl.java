package com.nttdata.ems.service.impl;

import com.nttdata.ems.dto.EmployeeRequestDto;
import com.nttdata.ems.dto.EmployeeResponseDto;
import com.nttdata.ems.exception.DuplicateResourceException;
import com.nttdata.ems.exception.ResourceNotFoundException;
import com.nttdata.ems.mapper.EmployeeMapper;
import com.nttdata.ems.model.Department;
import com.nttdata.ems.model.Employee;
import com.nttdata.ems.repository.DepartmentRepository;
import com.nttdata.ems.repository.EmployeeRepository;
import com.nttdata.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    public EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto) {
        // Enforce email uniqueness
        if (employeeRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", requestDto.getEmail());
        }

        // Fetch associated department
        Department department = departmentRepository.findById(requestDto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", requestDto.getDepartmentId()));

        Employee employee = employeeMapper.toEntity(requestDto);
        employee.setDepartment(department);

        Employee savedEmployee = employeeRepository.save(employee);
        return employeeMapper.toResponseDto(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        return employeeMapper.toResponseDto(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDto> getAllEmployees(Long departmentId, String search, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.DESC.name())
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Fetch paginated results via the repository's search method
        Page<Employee> employees = employeeRepository.searchEmployees(departmentId, search, pageable);

        return employees.map(employeeMapper::toResponseDto);
    }

    @Override
    @Transactional
    public EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto requestDto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        // Check email uniqueness if email is changing
        if (!employee.getEmail().equalsIgnoreCase(requestDto.getEmail()) && 
            employeeRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", requestDto.getEmail());
        }

        // Check department update
        if (!employee.getDepartment().getId().equals(requestDto.getDepartmentId())) {
            Department department = departmentRepository.findById(requestDto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", requestDto.getDepartmentId()));
            employee.setDepartment(department);
        }

        employeeMapper.updateEntityFromDto(requestDto, employee);
        Employee updatedEmployee = employeeRepository.save(employee);
        return employeeMapper.toResponseDto(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        employeeRepository.delete(employee);
    }
}
