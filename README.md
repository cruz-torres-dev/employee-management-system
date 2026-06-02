# Employee Management System (EMS) REST API

[![Java Version](https://img.shields.io/badge/Java-17%20%2F%2021-orange.svg?style=flat-square&logo=openjdk)](https://openjdk.org/)
[![Spring Boot Version](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Build Status](https://img.shields.io/badge/Maven-Build%20Passing-blue.svg?style=flat-square&logo=apachemaven)](https://maven.apache.org/)
[![NTT DATA Portfolio](https://img.shields.io/badge/Candidate-NTT%20DATA%20Portfolio-004B87.svg?style=flat-square&logo=accenture)](https://www.nttdata.com/)

An enterprise-grade, high-performance **Employee Management System (EMS) REST API** built with **Java 17**, **Spring Boot 3.x**, **Spring Data JPA**, and **MySQL**. 

This system represents a production-ready showcase of clean architecture, SOLID principles, robust validation, dynamic telemetry, and strict decoupling of persistence models from transmission payloads using DTOs. Specifically crafted as a **Junior Java Backend Developer portfolio piece for NTT DATA**.

---

## 🏗️ Architectural Overview & Design Patterns

The project enforces a strict **n-tier (Layered) Architecture** with unidirectional dependencies to maximize decoupling, testability, and code maintenance:

```
[Client / Swagger UI]
         │
         ▼
 ┌──────────────┐
 │ Controller   │ ◄── [GlobalExceptionHandler] (Intercepts Validation/Domain Errors)
 └──────┬───────┘
        │ (Uses validation-annotated DTOs)
        ▼
 ┌──────────────┐
 │   Service    │ ◄── [Mapper Utilities] (Translates DTOs ◄─► Entities)
 └──────┬───────┘
        │ (Encapsulates transactional business logic)
        ▼
 ┌──────────────┐
 │  Repository  │
 └──────┬───────┘
        │ (Inherits JpaRepository & Custom JPQL Queries)
        ▼
 ┌──────────────┐
 │   Database   │ (MySQL for Prod / H2 In-Memory for Zero-Setup Dev)
 └──────────────┘
```

### Key Design Highlights:
* **Interface-Driven Design**: The Service layer is written against interfaces (e.g., `EmployeeService`) to enforce decoupling and support seamless alternate implementations or mock injections.
* **Model-DTO Decoupling**: JPA entities never escape the service boundaries. The API strictly consumes `RequestDto` records and yields flat `ResponseDto` payloads, keeping the external contract highly cohesive and immune to internal schema changes.
* **Safe Lombok Practices**: Replaced recursive risk generators like Lombok's `@Data` or `@ToString` on entities with selective `@Getter`, `@Setter`, `@Builder`, and `@NoArgsConstructor` annotations, bypassing circular references during JPA associations.
* **Rich DTO Telemetry**: The `DepartmentResponseDto` automatically calculates aggregate department metrics (average salary and total employees) dynamically during mapper translation without incurring costly extra SQL joins.

---

## 📊 Database Design (ER Diagram)

The system manages a strong **One-to-Many** bidirectional relationship between `Department` and `Employee` tables, ensuring full integrity through cascading constraints.

```mermaid
erDiagram
    DEPARTMENT ||--o{ EMPLOYEE : "has"
    
    DEPARTMENT {
        Long id PK "AUTO_INCREMENT"
        String name "VARCHAR(100) UNIQUE, NOT NULL"
        String code "VARCHAR(20) UNIQUE, NOT NULL"
        String description "VARCHAR(500)"
    }
    
    EMPLOYEE {
        Long id PK "AUTO_INCREMENT"
        String first_name "VARCHAR(50) NOT NULL"
        String last_name "VARCHAR(50) NOT NULL"
        String email "VARCHAR(100) UNIQUE, NOT NULL"
        String phone_number "VARCHAR(20)"
        Double salary "DOUBLE NOT NULL"
        Date hire_date "DATE NOT NULL"
        Long department_id FK "NOT NULL"
    }
```

---

## 🛠️ Technology Stack

* **Core Runtime**: Java 17
* **Framework**: Spring Boot 3.2.5 (Web, Data JPA, Validation)
* **ORM Engine**: Hibernate 6.x
* **Build tool**: Apache Maven 3.9+
* **Databases**: 
  * **MySQL 8.x** (Production Profile)
  * **H2 Database** (Development In-Memory Profile)
* **API Documentation**: Springdoc OpenAPI / Swagger UI 2.5.0
* **Testing Library**: JUnit 5, Mockito, MockMvc
* **Boilerplate Reducer**: Lombok 1.18.x

---

## ⚡ Quick Start & Running Guide

The application is pre-configured with **Spring Boot Profiles** to provide both an instant, zero-setup evaluation environment and a production-grade MySQL configuration.

### Option A: Zero-Configuration Run (Recommended for Reviewers)
Runs the application with the **`dev` profile**, utilizing an **in-memory H2 Database** and **automatically seeding 4 departments and 5 sample employees**.

1. Clone the repository and navigate to the project directory:
   ```bash
   git clone <repository-url>
   cd Employee-Management-System
   ```
2. Build the project and run the Spring Boot app using the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(On Windows Command Prompt: `mvnw.cmd spring-boot:run`)*
3. The server starts instantly on port `8080`! 
   * **Swagger UI API Specs**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
   * **In-Memory H2 Database Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:emsdb`, Username: `sa`, Password: `sa`)

---

### Option B: Local MySQL Run (Production Profile)
Targets the **`prod` profile**, connecting to a physical MySQL database.

1. Create a MySQL database named `ems_db`:
   ```sql
   CREATE DATABASE ems_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Configure your MySQL credentials. You can set them as environment variables (highly recommended for security) or edit `src/main/resources/application-prod.yml`:
   ```bash
   export DB_HOST=localhost
   export DB_PORT=3306
   export DB_NAME=ems_db
   export DB_USER=your_mysql_username
   export DB_PASSWORD=your_mysql_password
   ```
3. Run the application specifying the `prod` active profile:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
   ```

---

## 🧪 Testing Suite

To demonstrate production-ready coverage, the project includes:
* **Service Unit Tests**: Utilizing JUnit 5 and Mockito to assert isolated business rule validation, entity creations, updates, and custom constraint check behavior.
* **Web Slice Integration Tests**: Using `@WebMvcTest` and `MockMvc` to test controller serialization, validation interception, routing behavior, and response payloads.

Run all tests instantly:
```bash
./mvnw clean test
```

---

## 📖 REST API Reference & Payload Specifications

Below are sample HTTP requests and responses for the core endpoints. For complete dynamic documentation and manual execution, visit [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

### 🏷️ Department Management Endpoints

#### 1. Create a Department
* **Endpoint**: `POST /api/v1/departments`
* **Request Payload**:
  ```json
  {
    "name": "Research and Development",
    "code": "RND",
    "description": "Leading product innovation and technological breakthroughs."
  }
  ```
* **Response Payload (`201 Created`)**:
  ```json
  {
    "id": 5,
    "name": "Research and Development",
    "code": "RND",
    "description": "Leading product innovation and technological breakthroughs.",
    "employeeCount": 0,
    "averageSalary": 0.0
  }
  ```

#### 2. Get Department by ID
* **Endpoint**: `GET /api/v1/departments/2`
* **Response Payload (`200 OK`)** - *Note the dynamic telemetry calculations!*:
  ```json
  {
    "id": 2,
    "name": "Engineering",
    "code": "ENG",
    "description": "Software development, systems architecture, and technical innovation.",
    "employeeCount": 2,
    "averageSalary": 90000.00
  }
  ```

#### 3. List All Departments
* **Endpoint**: `GET /api/v1/departments`
* **Response Payload (`200 OK`)**:
  ```json
  [
    {
      "id": 1,
      "name": "Human Resources",
      "code": "HR",
      "description": "Talent acquisition and employee relations.",
      "employeeCount": 1,
      "averageSalary": 75000.0
    },
    {
      "id": 2,
      "name": "Engineering",
      "code": "ENG",
      "description": "Software development and technical innovation.",
      "employeeCount": 2,
      "averageSalary": 90000.0
    }
  ]
  ```

---

### 👥 Employee Management Endpoints

#### 1. Create an Employee
* **Endpoint**: `POST /api/v1/employees`
* **Request Payload**:
  ```json
  {
    "firstName": "Jane",
    "lastName": "Miller",
    "email": "jane.miller@nttdata.example.com",
    "phoneNumber": "+1 (555) 654-3210",
    "salary": 92000.00,
    "hireDate": "2024-05-15",
    "departmentId": 2
  }
  ```
* **Response Payload (`201 Created`)**:
  ```json
  {
    "id": 6,
    "firstName": "Jane",
    "lastName": "Miller",
    "email": "jane.miller@nttdata.example.com",
    "phoneNumber": "+1 (555) 654-3210",
    "salary": 92000.0,
    "hireDate": "2024-05-15",
    "departmentId": 2,
    "departmentName": "Engineering"
  }
  ```

#### 2. Search Employees (With Pagination & Sorting)
* **Endpoint**: `GET /api/v1/employees?departmentId=2&search=jane&page=0&size=5&sortBy=salary&sortDir=desc`
* **Response Payload (`200 OK`)**:
  ```json
  {
    "content": [
      {
        "id": 2,
        "firstName": "Alice",
        "lastName": "Smith",
        "email": "alice.smith@nttdata.example.com",
        "phoneNumber": "+1 (555) 987-6543",
        "salary": 95000.0,
        "hireDate": "2022-06-01",
        "departmentId": 2,
        "departmentName": "Engineering"
      },
      {
        "id": 6,
        "firstName": "Jane",
        "lastName": "Miller",
        "email": "jane.miller@nttdata.example.com",
        "phoneNumber": "+1 (555) 654-3210",
        "salary": 92000.0,
        "hireDate": "2024-05-15",
        "departmentId": 2,
        "departmentName": "Engineering"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 5,
      "sort": {
        "empty": false,
        "sorted": true,
        "unsorted": false
      },
      "offset": 0,
      "unpaged": false,
      "paged": true
    },
    "totalPages": 1,
    "totalElements": 2,
    "last": true,
    "size": 5,
    "number": 0,
    "sort": {
      "empty": false,
      "sorted": true,
      "unsorted": false
    },
    "numberOfElements": 2,
    "first": true,
    "empty": false
  }
  ```

---

### ⚠️ Error Handling Payload Specifications

The application uses an `@RestControllerAdvice` global interceptor to transform raw system stack traces into clean, typed, user-facing JSON messages.

#### 1. JSR-380 Input Validation Violation (`400 Bad Request`)
Triggered when requesting values that violate constraints (e.g., negative salary, blank names, bad email format).
* **Response Payload**:
  ```json
  {
    "timestamp": "2026-06-02T02:15:30.123456",
    "message": "Validation failed",
    "details": "uri=/api/v1/employees",
    "errorCode": "VALIDATION_ERROR",
    "validationErrors": {
      "salary": "Salary must be greater than zero",
      "email": "Email should be valid"
    }
  }
  ```

#### 2. Unique Field Constraint Clash (`409 Conflict`)
Triggered when creating/updating an email or department code that is already in use.
* **Response Payload**:
  ```json
  {
    "timestamp": "2026-06-02T02:16:45.987654",
    "message": "Employee already exists with email : 'john.doe@nttdata.example.com'",
    "details": "uri=/api/v1/employees",
    "errorCode": "DUPLICATE_RESOURCE"
  }
  ```

#### 3. Database Record Not Found (`404 Not Found`)
Triggered when querying a non-existent database resource.
* **Response Payload**:
  ```json
  {
    "timestamp": "2026-06-02T02:17:10.111222",
    "message": "Employee not found with id : '99'",
    "details": "uri=/api/v1/employees/99",
    "errorCode": "RESOURCE_NOT_FOUND"
  }
  ```

---

## 💼 Why this project is NTT DATA ready

This backend project exemplifies professional standards highly valued in international technical consulting:
1. **Clean Code & Strict Layering**: High cohesion and loose coupling between controller, service, repository, and mapper modules.
2. **SOLID Alignment**: Special attention to Single Responsibility (Mappers handle mapping, Services handle transaction orchestration) and Dependency Inversion.
3. **Defense in Depth**: Rigid validation at the presentation layer (DTO JSR-380) backed by database integrity constraints (Unique keys, Foreign keys, JPA Cascade rules).
4. **Developer Experience (DX) Focus**: Ready-to-go H2 in-memory environment, seeded test data, complete Swagger page, and a fully structured testing suite to ensure high confidence modifications.
