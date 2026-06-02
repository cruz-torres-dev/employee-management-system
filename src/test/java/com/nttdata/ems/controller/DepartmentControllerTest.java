package com.nttdata.ems.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.ems.dto.DepartmentRequestDto;
import com.nttdata.ems.dto.DepartmentResponseDto;
import com.nttdata.ems.service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartmentService departmentService;

    private DepartmentRequestDto validRequestDto;
    private DepartmentResponseDto responseDto;

    @BeforeEach
    void setUp() {
        validRequestDto = DepartmentRequestDto.builder()
                .name("Engineering")
                .code("ENG")
                .description("Software engineering department")
                .build();

        responseDto = DepartmentResponseDto.builder()
                .id(1L)
                .name("Engineering")
                .code("ENG")
                .description("Software engineering department")
                .employeeCount(0)
                .averageSalary(0.0)
                .build();
    }

    @Test
    void createDepartment_Success() throws Exception {
        // Arrange
        when(departmentService.createDepartment(any(DepartmentRequestDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Engineering"))
                .andExpect(jsonPath("$.code").value("ENG"));
    }

    @Test
    void createDepartment_BadRequest_WhenValidationFails() throws Exception {
        // Arrange
        DepartmentRequestDto invalidRequest = DepartmentRequestDto.builder()
                .name("") // blank - triggers validation error
                .code("ENG")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors.name").exists());
    }

    @Test
    void getAllDepartments_Success() throws Exception {
        // Arrange
        when(departmentService.getAllDepartments()).thenReturn(Collections.singletonList(responseDto));

        // Act & Assert
        mockMvc.perform(get("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Engineering"))
                .andExpect(jsonPath("$[0].code").value("ENG"));
    }
}
