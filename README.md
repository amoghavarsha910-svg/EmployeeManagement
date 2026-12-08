# Employee Management System (PeopleOps)

A full-stack Employee Directory and Workforce Reporting web application built with **Spring Boot**, **Spring Data JPA (Hibernate)**, **Jakarta Validation**, **MySQL**, and a clean **HTML/CSS/JavaScript** frontend. It supports full CRUD operations on employee records along with dynamic workforce reports filtering by name prefix, minimum experience, and minimum basic salary.

---

## Problem Statement

Organizations and academic/enterprise management systems frequently manage employee records across scattered spreadsheets or unvalidated scripts, leading to inconsistent data types (such as malformed joining dates or salary values), slow manual filtering for HR/workforce queries, and unhandled backend errors when database or validation issues occur.

There is a need for a centralized, reliable web application and REST API that:
- Persists structured employee records (`empno`, `emp_name`, `doj`, `gender`, `bsalary`) in a relational database (**MySQL**).
- Enforces clean data transfer, input validation, and structured error responses across the backend.
- Provides an intuitive directory UI for creating, viewing, updating, and deleting employees while running quick workforce reports without manual SQL queries.

---

## Introduction & What We Are Going to Solve

**Employee Management System** serves as a lightweight workforce directory (**PeopleOps**) backed by a layered Spring Boot REST API (`/api/v1/employees`) and served directly by Spring Boot's static web layer (`http://localhost:8080`).

### Problems Solved
1. **Structured Employee Lifecycle Management (CRUD):** Add new employees, view the complete directory with total headcount, edit existing employee attributes, and remove records with changes persisted in MySQL.
2. **Instant Workforce Reporting & Filtering:** Query subsets of employees quickly by:
   - **Name prefix** (`/api/v1/employees/reports/prefix?letter=...`)
   - **Minimum experience in years** (`/api/v1/employees/reports/experience?years=...`)
   - **Minimum basic salary** (`/api/v1/employees/reports/salary?minSalary=...`)
3. **Consistent API Contracts & Error Handling:** Separates persistence entities (`Employee`) from API payloads (`EmployeeDTO`), handles missing records cleanly via `EmployeeNotFoundException`, and formats unexpected or invalid requests through a centralized `ApiExceptionHandler`.
4. **Reproducible Local Setup:** Uses Maven Wrapper (`mvnw` / `mvnw.cmd`) and explicit MySQL schema mapping (`employee_db.employee`) so the project builds and runs consistently across environments.

---

## Tech Stack & Technologies Used

### Backend
- **Java 21** (compiled via Maven Wrapper `mvnw.cmd` / `mvnw`)
- **Spring Boot 4.2.0** (Spring Web / MVC, auto-configuration, embedded Apache Tomcat)
- **Spring Data JPA & Hibernate ORM** (entity mapping, repository queries, `MySQLDialect`)
- **Jakarta Bean Validation** (request/DTO validation constraints)
- **Maven** (`pom.xml` dependency and build management)

### Database
- **MySQL 8.0** (`employee_db` database, `employee` table with `empno`, `emp_name`, `doj`, `gender`, `bsalary`)
- **MySQL Connector/J** & **HikariCP** connection pooling

### Frontend & Tooling
- **HTML5, CSS3, and Vanilla JavaScript** (`src/main/resources/static/index.html`, `css/style.css`, `js/app.js`)
- **Git & GitHub** (`amoghavarsha910-svg/EmployeeManagement`)
- **VS Code** & **MySQL Workbench**

---

## System Architecture

The application follows a classic **layered client–server architecture** packaged inside a single Spring Boot service:

```text
+-----------------------------------------------------------------------+
|                        Browser / Client UI                            |
|           http://localhost:8080 (index.html, style.css, app.js)       |
+-----------------------------------+-----------------------------------+
                                    | HTTP (JSON / REST)
                                    v
+-----------------------------------------------------------------------+
|                    Spring Boot Web Layer (Tomcat)                     |
|  +-------------------------+      +-------------------------------+   |
|  |   EmployeeController    |      |      ApiExceptionHandler      |   |
|  |  (/api/v1/employees/**) |      |  (@RestControllerAdvice ->    |   |
|  +------------+------------+      |   structured JSON errors)     |   |
|               |                   +---------------+---------------+   |
|               v                                   ^                   |
|  +-------------------------+                      |                   |
|  |     EmployeeDTO         |----------------------+                   |
|  |  (API request/response) |                                           |
|  +------------+------------+                                          |
+---------------|-------------------------------------------------------+
                |
                v
+-----------------------------------------------------------------------+
|                      Service & Persistence Layer                      |
|  +-------------------------+      +-------------------------------+   |
|  |  EmployeeService / Impl |----->|      EmployeeRepository       |   |
|  |  (CRUD & report logic)  |      |   (Spring Data JPA / CRUD)    |   |
|  +------------+------------+      +---------------+---------------+   |
|               |                                   |                   |
|               v                                   v                   |
|  +-----------------------------------------------------------------+  |
|  |                 Employee Entity (JPA / Hibernate)               |  |
|  |         empno | emp_name | doj | gender | bsalary             |  |
|  +--------------------------------+--------------------------------+  |
+-----------------------------------|-----------------------------------+
                                    | JDBC (HikariCP)
                                    v
+-----------------------------------------------------------------------+
|                     MySQL 8.0 (employee_db.employee)                |
+-----------------------------------------------------------------------+





<img width="1857" height="885" alt="image1" src="https://github.com/user-attachments/assets/6dd5438a-a05a-474b-bb33-e6f5e3374cb5" />
<img width="727" height="700" alt="image2" src="https://github.com/user-attachments/assets/4474feeb-becc-4c9e-8a67-98ea876e0abc" />
<img width="727" height="700" alt="image2" src="https://github.com/user-attachments/assets/6fa3e7ca-812f-4e3e-a645-a9ff0e5c4635" />
<img width="1857" height="885" alt="image1" src="https://github.com/user-attachments/assets/69bbf30a-c1c2-4a67-aa91-591772985059" />

