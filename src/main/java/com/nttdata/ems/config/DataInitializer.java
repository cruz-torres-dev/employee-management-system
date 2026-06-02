package com.nttdata.ems.config;

import com.nttdata.ems.model.Department;
import com.nttdata.ems.model.Employee;
import com.nttdata.ems.repository.DepartmentRepository;
import com.nttdata.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing sample data for development profile (H2)...");

        // 1. Create Departments
        Department hr = Department.builder()
                .name("Human Resources")
                .code("HR")
                .description("Talent acquisition, employee relations, and organizational development.")
                .build();

        Department eng = Department.builder()
                .name("Engineering")
                .code("ENG")
                .description("Software development, systems architecture, and technical innovation.")
                .build();

        Department fin = Department.builder()
                .name("Finance")
                .code("FIN")
                .description("Financial planning, budgeting, accounting, and compliance.")
                .build();

        Department mkt = Department.builder()
                .name("Sales & Marketing")
                .code("MKT")
                .description("Customer acquisition, branding, and global marketing strategies.")
                .build();

        departmentRepository.saveAll(Arrays.asList(hr, eng, fin, mkt));
        log.info("Successfully seeded 4 departments.");

        // 2. Create Employees and associate with departments
        Employee emp1 = Employee.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@nttdata.example.com")
                .phoneNumber("+1 (555) 123-4567")
                .salary(85000.0)
                .hireDate(LocalDate.of(2023, 3, 15))
                .department(eng)
                .build();

        Employee emp2 = Employee.builder()
                .firstName("Alice")
                .lastName("Smith")
                .email("alice.smith@nttdata.example.com")
                .phoneNumber("+1 (555) 987-6543")
                .salary(95000.0)
                .hireDate(LocalDate.of(2022, 6, 1))
                .department(eng)
                .build();

        Employee emp3 = Employee.builder()
                .firstName("Robert")
                .lastName("Johnson")
                .email("robert.johnson@nttdata.example.com")
                .phoneNumber("+1 (555) 234-5678")
                .salary(75000.0)
                .hireDate(LocalDate.of(2024, 1, 10))
                .department(hr)
                .build();

        Employee emp4 = Employee.builder()
                .firstName("Emily")
                .lastName("Davis")
                .email("emily.davis@nttdata.example.com")
                .phoneNumber("+1 (555) 876-5432")
                .salary(110000.0)
                .hireDate(LocalDate.of(2021, 11, 20))
                .department(fin)
                .build();

        Employee emp5 = Employee.builder()
                .firstName("Michael")
                .lastName("Wilson")
                .email("michael.wilson@nttdata.example.com")
                .phoneNumber("+1 (555) 345-6789")
                .salary(68000.0)
                .hireDate(LocalDate.of(2024, 2, 1))
                .department(mkt)
                .build();

        employeeRepository.saveAll(Arrays.asList(emp1, emp2, emp3, emp4, emp5));
        log.info("Successfully seeded 5 employees across various departments.");
        log.info("Database seeding complete.");
    }
}
