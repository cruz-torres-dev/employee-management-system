package com.nttdata.ems.controller;

import com.nttdata.ems.dto.DepartmentRequestDto;
import com.nttdata.ems.dto.DepartmentResponseDto;
import com.nttdata.ems.exception.ErrorDetails;
import com.nttdata.ems.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department Management", description = "REST APIs for creating, reading, updating, and deleting company departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(summary = "Create a new department", description = "Creates a new department record in the system with validated unique name and code.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Department created successfully", 
                    content = @Content(schema = @Schema(implementation = DepartmentResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation constraints failed", 
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "409", description = "Department with same name or code already exists", 
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @PostMapping
    public ResponseEntity<DepartmentResponseDto> createDepartment(@Valid @RequestBody DepartmentRequestDto requestDto) {
        DepartmentResponseDto responseDto = departmentService.createDepartment(requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Get department by ID", description = "Retrieves details of a specific department by its database primary key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Department retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DepartmentResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Department not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponseDto> getDepartmentById(
            @Parameter(description = "Department Database ID", required = true) @PathVariable Long id) {
        DepartmentResponseDto responseDto = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Get department by code", description = "Retrieves details of a specific department by its unique alpha-numeric code.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Department retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DepartmentResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Department not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @GetMapping("/code/{code}")
    public ResponseEntity<DepartmentResponseDto> getDepartmentByCode(
            @Parameter(description = "Unique Department Code (e.g. FIN, HR, RND)", required = true) @PathVariable String code) {
        DepartmentResponseDto responseDto = departmentService.getDepartmentByCode(code);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "List all departments", description = "Fetches a simple list of all department records in the database, including employee count and average salary telemetry.")
    @ApiResponse(responseCode = "200", description = "List retrieved successfully",
            content = @Content(schema = @Schema(implementation = DepartmentResponseDto.class)))
    @GetMapping
    public ResponseEntity<List<DepartmentResponseDto>> getAllDepartments() {
        List<DepartmentResponseDto> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(departments);
    }

    @Operation(summary = "Update an existing department", description = "Updates an existing department's name, code, or description. Respects constraints mapping.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Department updated successfully",
                    content = @Content(schema = @Schema(implementation = DepartmentResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation errors found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "404", description = "Department not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "409", description = "Clash on name or code with another department",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponseDto> updateDepartment(
            @Parameter(description = "Department Database ID", required = true) @PathVariable Long id,
            @Valid @RequestBody DepartmentRequestDto requestDto) {
        DepartmentResponseDto responseDto = departmentService.updateDepartment(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Delete department", description = "Deletes a department and cascadingly deletes all its employees from the system.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Department deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Department not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(
            @Parameter(description = "Department Database ID", required = true) @PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
