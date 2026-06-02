package com.nttdata.ems.controller;

import com.nttdata.ems.dto.EmployeeRequestDto;
import com.nttdata.ems.dto.EmployeeResponseDto;
import com.nttdata.ems.exception.ErrorDetails;
import com.nttdata.ems.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "REST APIs for managing company employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Register a new employee", description = "Creates a new employee record and binds them to the specified department.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee created successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation errors or invalid payloads",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "404", description = "Specified Department ID does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "409", description = "Email is already registered by another employee",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @PostMapping
    public ResponseEntity<EmployeeResponseDto> createEmployee(@Valid @RequestBody EmployeeRequestDto requestDto) {
        EmployeeResponseDto responseDto = employeeService.createEmployee(requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Get employee by ID", description = "Fetches complete details for a single employee using their primary key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> getEmployeeById(
            @Parameter(description = "Employee Database ID", required = true) @PathVariable Long id) {
        EmployeeResponseDto responseDto = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Search & list employees dynamically", description = "Fetches a paginated, sorted list of employees. Filterable optionally by department and a keyword search on names/email.")
    @ApiResponse(responseCode = "200", description = "Paginated list retrieved successfully")
    @GetMapping
    public ResponseEntity<Page<EmployeeResponseDto>> getAllEmployees(
            @Parameter(description = "Filter by Department ID (Optional)") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "Free text search across names and email (Optional)") @RequestParam(required = false) String search,
            @Parameter(description = "Page number index (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (records per page)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field name") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Page<EmployeeResponseDto> employees = employeeService.getAllEmployees(departmentId, search, page, size, sortBy, sortDir);
        return ResponseEntity.ok(employees);
    }

    @Operation(summary = "Update employee details", description = "Updates an employee's details (such as salary, email, name, or changes their department assignment).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated successfully",
                    content = @Content(schema = @Schema(implementation = EmployeeResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation errors found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "404", description = "Employee or target Department not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class))),
            @ApiResponse(responseCode = "409", description = "Updated email is already in use by another employee",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(
            @Parameter(description = "Employee Database ID", required = true) @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDto requestDto) {
        EmployeeResponseDto responseDto = employeeService.updateEmployee(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Terminate/Delete employee", description = "Permanently removes an employee from the system registry.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee removed successfully"),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ErrorDetails.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "Employee Database ID", required = true) @PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
