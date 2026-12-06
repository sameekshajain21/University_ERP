# UnivBuddy

A backend ERP platform for university management, built with **Java 17**, **Spring Boot**, and **PostgreSQL**. Exposes a clean set of RESTful APIs to manage courses, assessments, and users — with role-based access control enforced at every endpoint.

---

## Features

- **Course Management** — Create, update, and query courses with structured metadata
- **Assessment Tracking** — Manage assessments linked to courses, with submission and grading workflows
- **Role-Based Authentication & Authorization** — Distinct access levels for students, instructors, and admins using Spring Security
- **Relational Database Design** — Normalized PostgreSQL schema modelling university entities and their relationships
- **MVC Architecture** — Clean separation across Controller → Service → Repository layers via Spring Data JPA

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot |
| ORM | Spring Data JPA (Hibernate) |
| Database | PostgreSQL |
| Architecture | MVC (REST) |
| Auth | Spring Security (role-based) |

---

## API Overview

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/auth/register` | Public | Register a new user |
| `POST` | `/auth/login` | Public | Authenticate and receive token |
| `GET` | `/courses` | Student, Instructor, Admin | List all courses |
| `POST` | `/courses` | Admin | Create a new course |
| `GET` | `/courses/{id}/assessments` | Student, Instructor | Get assessments for a course |
| `POST` | `/courses/{id}/assessments` | Instructor, Admin | Add an assessment |
| `GET` | `/admin/users` | Admin | View all registered users |

---

## Database Schema (Simplified)

```
Users ──< Enrollments >── Courses ──< Assessments
  │                           │
Roles                     Instructors
```

- `Users` — stores credentials, role, and profile info
- `Courses` — course metadata, linked to an instructor
- `Enrollments` — many-to-many join between users and courses
- `Assessments` — linked to a course, with type, deadline, and max marks

---

## Project Structure

```
src/
├── main/
│   ├── java/com/univbuddy/
│   │   ├── controller/       # REST controllers
│   │   ├── service/          # Business logic
│   │   ├── repository/       # JPA repositories
│   │   ├── model/            # JPA entity classes
│   │   ├── dto/              # Request/Response DTOs
│   │   └── security/         # Spring Security config, JWT filter
│   └── resources/
│       └── application.properties
```

---

## Getting Started

### Prerequisites
- Java 17+
- PostgreSQL 14+
- Maven

### Setup

```bash
# Clone the repo
git clone https://github.com/sameekshajain21/UnivBuddy.git
cd UnivBuddy

# Configure your database in src/main/resources/application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/univbuddy
spring.datasource.username=your_username
spring.datasource.password=your_password

# Build and run
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

---

## What I Learned

- Designing normalized relational schemas for domain-rich applications
- Implementing JWT-based stateless auth with Spring Security
- Structuring a layered Spring Boot application cleanly for maintainability
- Writing efficient JPQL queries and understanding JPA fetch strategies

