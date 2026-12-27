# ExamPro – Online Examination System

A desktop-based Online Examination System developed using **Java 21, Java Swing, MySQL 8, JDBC, BCrypt, and Maven**.

ExamPro provides separate interfaces for administrators and students, supporting examination management, question management, online examinations, and result tracking.

## Features

- User registration and login
- Role-based access for Admin and Student
- Secure password hashing using BCrypt
- Examination creation and management
- Question and option management
- Student management
- Timed examination interface
- Automatic result calculation
- Examination history and result viewing
- Database initialization and sample data seeding

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core programming language |
| Java Swing | Desktop GUI |
| MySQL 8 | Database |
| JDBC | Database connectivity |
| BCrypt | Password hashing |
| Maven | Dependency and build management |

## Project Architecture

The project follows a layered MVC / Service / DAO architecture.

Main package structure under `src/main/java/com/exampro/`:

- `config/` – Application configuration, database configuration, and data seeding.
- `model/` – User, Exam, Question, Option, ExamAttempt, StudentAnswer, and ExamResult entities.
- `dao/` – Database access objects using JDBC and prepared statements.
- `service/` – Authentication, user, examination, and result business logic.
- `ui/` – Login, registration, admin dashboard, student dashboard, examination, and result interfaces.
- `util/` – Password, validation, theme, session, and date/time utilities.

## Prerequisites

Before running ExamPro, install:

- Java JDK 21 or later
- Apache Maven 3.9+
- MySQL Server 8.0+

## Database Setup

1. Start your MySQL server.
2. Create the database:

```sql
CREATE DATABASE IF NOT EXISTS exampro_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

3. Navigate to `src/main/resources/`.
4. Copy `db.properties.example` and rename the copy to `db.properties`.
5. Update the database username, password, and connection details in `db.properties`.

**Important:** Do not upload your actual `db.properties` file or database credentials to GitHub.

On the first application launch, ExamPro initializes the database schema and sample data using its database initialization and seeding components.

## Build, Test and Run

Open a terminal in the project directory.

**Run tests:**

```bash
mvn test
```

**Build the application:**

```bash
mvn clean package
```
```

## Default Demo Credentials

The following accounts are provided for testing, if seeded by the application:

| Role | Username | Password |
|---|---|---|
| Admin | admin | Admin@123 |
| Student | student | Student@123 |

Change demo credentials before using the application in a real environment.

## Project Purpose

ExamPro was developed as part of the **Oasis Infobyte Internship – Java Development Task 4** to demonstrate Java desktop application development, object-oriented programming, database connectivity, layered architecture, and examination management functionality.