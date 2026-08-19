# Employee Learning & Certification Service

HRMS / Learning domain microservice for managing employee courses, enrolments, assessments, and certifications.

**Developer:** Abitha Kulanthvel
**Domain:** HRMS / Learning
**Note:** This is a fresh, independent service — it does not depend on or reuse the Phase 1 Employee Helpdesk implementation.

---

## 1. Tech Stack

| Layer          | Technology                          |
|----------------|--------------------------------------|
| Language       | Java 21                              |
| Framework      | Spring Boot 3.3.4                    |
| Security       | Spring Security + JWT (jjwt 0.11.5)  |
| Persistence    | Spring Data JPA / Hibernate          |
| Database       | PostgreSQL (H2 for tests)            |
| API Docs       | springdoc-openapi / Swagger UI       |
| Testing        | JUnit 5 + Mockito + MockMvc          |
| Build          | Maven                                |
| Containerization | Docker / docker-compose            |

## 2. Core Entities

- **Course** — title, description, duration, category
- **LearningPlan** — an employee's planned courses with a target completion date
- **Enrollment** — links an Employee to a Course, tracks status (`ENROLLED` → `IN_PROGRESS` → `COMPLETED`) and progress %
- **Assessment** — belongs to a Course; defines total marks and a passing threshold
- **AssessmentSubmission** — a scored attempt at an Assessment by an Employee
- **Certification** — auto-issued to an Employee when they pass a Course's Assessment

Supporting entities: **User** (login credentials + role) and **Employee** (profile, linked 1:1 to User).

## 3. Getting Started

### Option A — Docker Compose (recommended)

```bash
docker-compose up --build
```

This starts PostgreSQL and the application together. The API will be available at `http://localhost:8080`.

### Option B — Run locally with Maven

1. Start a local PostgreSQL instance and create a database:
   ```sql
   CREATE DATABASE learning_certification_db;
   ```
2. Set environment variables (or edit `src/main/resources/application.yml` directly):
   ```bash
   export DB_HOST=localhost
   export DB_PORT=5432
   export DB_NAME=learning_certification_db
   export DB_USERNAME=postgres
   export DB_PASSWORD=postgres
   export JWT_SECRET=ChangeThisSuperSecretKeyForJWTSigningInProductionEnvironment123456
   ```
3. Build and run:
   ```bash
   mvn clean package
   java -jar target/employee-learning-certification.jar
   ```

### Running Tests

```bash
mvn test
```
Tests run against an in-memory H2 database (`application-test.yml`), so no external database is required to run the test suite.

## 4. API Documentation (Swagger)

Once the app is running:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 5. Authentication

All endpoints except `/api/auth/**` and the Swagger paths require a JWT Bearer token.

1. **Register:** `POST /api/auth/register`
   ```json
   {
     "username": "emp1",
     "email": "emp1@company.com",
     "password": "Secret123",
     "fullName": "Employee One",
     "department": "Engineering",
     "role": "EMPLOYEE"
   }
   ```
   `role` is optional and defaults to `EMPLOYEE`. Use `"role": "ADMIN"` to create an admin account (needed to create courses/assessments).

2. **Login:** `POST /api/auth/login` with `username` + `password` returns a fresh token.

3. Use the returned `token` in subsequent requests:
   ```
   Authorization: Bearer <token>
   ```

## 6. API Reference

| Method | Endpoint                                  | Access          | Description |
|--------|--------------------------------------------|-----------------|--------------|
| POST   | `/api/auth/register`                       | Public          | Register a user + employee profile, returns JWT |
| POST   | `/api/auth/login`                          | Public          | Login, returns JWT |
| POST   | `/api/courses`                             | ADMIN           | Create a course |
| GET    | `/api/courses`                             | Authenticated   | List all courses |
| GET    | `/api/courses/{id}`                        | Authenticated   | Get a course by id |
| POST   | `/api/courses/{id}/enroll`                 | Authenticated   | Enroll the current employee (or a specified `employeeId`, ADMIN only) into a course |
| POST   | `/api/assessments`                         | ADMIN           | Create an assessment for a course |
| POST   | `/api/assessments/{id}/submit`             | Authenticated   | Submit a score; auto-issues a certification on pass |
| GET    | `/api/employees/{id}/courses`              | Authenticated   | Track an employee's enrolled courses and progress |
| GET    | `/api/employees/{id}/certifications`       | Authenticated   | List certifications issued to an employee |
| POST   | `/api/employees/me/learning-plans`         | Authenticated   | Create a learning plan for the current employee |
| GET    | `/api/employees/{id}/learning-plans`       | Authenticated   | List learning plans for an employee |

### Business Rules

- An employee cannot enroll in the same course twice (`409 Conflict`).
- Submitting an assessment for a course the employee is not enrolled in returns `400 Bad Request`.
- A passing submission (`score >= passingMarks`) marks the enrollment `COMPLETED` (100% progress) and issues a `Certification` with a unique certificate code (idempotent — resubmitting a pass won't create duplicates).
- A failing submission moves the enrollment to `IN_PROGRESS`.

## 7. Error Handling

All errors return a consistent JSON body via `GlobalExceptionHandler`:

```json
{
  "timestamp": "2026-08-18T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Course not found with id: 99",
  "path": "/api/courses/99"
}
```

| Status | Scenario |
|--------|----------|
| 400    | Validation failures, invalid business input (e.g. score > total marks, submitting without enrollment) |
| 401    | Missing/invalid JWT, bad login credentials |
| 403    | Authenticated but lacking the required role |
| 404    | Resource not found (course, employee, assessment, etc.) |
| 409    | Conflicts (duplicate username/email, duplicate enrollment) |
| 500    | Unexpected server errors |

## 8. Postman Collection

Import [`postman/Employee-Learning-Certification.postman_collection.json`](postman/Employee-Learning-Certification.postman_collection.json) into Postman. It includes:
- Auth (register admin, register employee, login) — auto-captures tokens into collection variables
- Courses (create, list, get, enroll) — auto-captures `courseId`
- Assessments (create, submit) — auto-captures `assessmentId`
- Employees (courses/progress, certifications, learning plans)

Run requests top-to-bottom on a fresh database to exercise the full workflow: register → create course → create assessment → enroll → submit → certification issued.

## 9. Project Structure

```
src/main/java/com/company/learning/
  config/         Security, JPA auditing, OpenAPI configuration
  security/       JWT utilities, filter, UserDetailsService
  entity/         JPA entities
  dto/request/    Request payloads (validated)
  dto/response/   Response payloads
  repository/     Spring Data JPA repositories
  service/        Service interfaces
  service/impl/   Service implementations (business logic)
  controller/     REST controllers
  exception/      Custom exceptions + GlobalExceptionHandler
```

## 10. Git Workflow

```
Branch: feature/abitha-learning-certification
```
Commit and push work to this branch and raise a pull request per the completion criteria.
