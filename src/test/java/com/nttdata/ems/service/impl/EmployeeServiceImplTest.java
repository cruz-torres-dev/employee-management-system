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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Department department;
    private Employee employee;
    private EmployeeRequestDto requestDto;
    private EmployeeResponseDto responseDto;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .id(1L)
                .name("Engineering")
                .code("ENG")
                .build();

        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@nttdata.example.com")
                .salary(80000.0)
                .hireDate(LocalDate.now())
                .department(department)
                .build();

        requestDto = EmployeeRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@nttdata.example.com")
                .salary(80000.0)
                .hireDate(LocalDate.now())
                .departmentId(1L)
                .build();

        responseDto = EmployeeResponseDto.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@nttdata.example.com")
                .salary(80000.0)
                .departmentId(1L)
                .departmentName("Engineering")
                .build();
    }

    @Test
    void createEmployee_Success() {
        // Arrange
        when(employeeRepository.existsByEmail(requestDto.getEmail())).thenReturn(false);
        when(departmentRepository.findById(requestDto.getDepartmentId())).thenReturn(Optional.of(department));
        when(employeeMapper.toEntity(requestDto)).thenReturn(employee);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(employeeMapper.toResponseDto(employee)).thenReturn(responseDto);

        // Act
        EmployeeResponseDto result = employeeService.createEmployee(requestDto);

        // Assert
        assertNotNull(result);
        assertEquals(responseDto.getId(), result.getId());
        assertEquals(responseDto.getEmail(), result.getEmail());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_ThrowsDuplicateResourceException() {
        // Arrange
        when(employeeRepository.existsByEmail(requestDto.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(requestDto));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_ThrowsDepartmentNotFoundException() {
        // Arrange
        when(employeeRepository.existsByEmail(requestDto.getEmail())).thenReturn(false);
        when(departmentRepository.findById(requestDto.getDepartmentId())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> employeeService.createEmployee(requestDto));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_Success() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponseDto(employee)).thenReturn(responseDto);

        // Act
        EmployeeResponseDto result = employeeService.getEmployeeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getEmployeeById_ThrowsResourceNotFoundException() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(1L));
    }
}
