# LibraDesk — Digital Library Management System

LibraDesk is a Java 21, Spring Boot 3.5, Spring Security 6, Spring Data JPA, Thymeleaf, and MySQL web application for managing a campus or community library.

## Requirements

- **JDK 21** (OpenJDK 21 or compatible)
- **MySQL 8.x** (or compatible MariaDB) for normal runtime
- **IntelliJ IDEA** (or any Maven-capable IDE)
- Internet access on first Maven import to download dependencies

Automated tests use an isolated in-memory **H2** database in MySQL compatibility mode so `./mvnw clean test` runs without requiring a local MySQL daemon.

## MySQL Setup

1. Install and start MySQL Server.
2. Connect using MySQL Workbench, CLI, or IntelliJ Database tool:
   ```sql
   CREATE DATABASE IF NOT EXISTS librarydesk_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
   (The JDBC URL also includes `createDatabaseIfNotExist=true`, so Hibernate will create the database automatically if the user has privileges.)
3. Default connection settings in `src/main/resources/application.properties`:
   - URL: `jdbc:mysql://localhost:3306/librarydesk_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`
   - Username: `root`
   - Password: *(blank by default)*

## Running in IntelliJ IDEA

1. Extract the ZIP archive.
2. In IntelliJ, choose **Open** and select the `library-management` folder (the folder containing `pom.xml`).
3. Set **Project SDK** and **Maven Importer JDK** to **Java 21**.
4. Wait for Maven to finish importing dependencies.
5. Open **Run → Edit Configurations... → LibraryManagementApplication**.
6. Under **Environment variables**, set your local MySQL credentials (never commit real passwords to git):
   ```text
   DB_USERNAME=root;DB_PASSWORD=your_mysql_password
   ```
   Optional overrides:
   - `DB_URL` — full JDBC URL
   - `SERVER_PORT` — HTTP port (default `8080`)
   - `FIRST_USER_ADMIN` — `true` (default) or `false`
   - `MAX_ACTIVE_BOOKS` — default `3`
   - `BORROW_DAYS` — default `14`
   - `FINE_PER_DAY` — default `5`
   - `RESERVATION_PICKUP_DAYS` — default `2`
   - `RESERVATION_EXPIRY_DELAY` — ISO-8601 duration, default `PT1M`
7. Run `LibraryManagementApplication`.
8. Open `http://localhost:8080` in your browser.

Schema updates use `spring.jpa.hibernate.ddl-auto=update` (additive updates; existing data is preserved). Back up any existing database before upgrading entities.

## First Administrator Setup (Security Warning)

For local academic/demo convenience, `app.security.first-user-admin` defaults to `true`:
- When the `users` table is **empty**, the **first** account registered at `/register` receives `ROLE_ADMIN`.
- Every subsequent registration receives `ROLE_USER`.

> **WARNING:** Do **not** leave `FIRST_USER_ADMIN=true` enabled on a publicly exposed production deployment. Provision administrator accounts through a controlled, secure process and set `FIRST_USER_ADMIN=false`.

## Running Tests & Packaging

macOS / Linux:
```bash
./mvnw clean test
./mvnw clean package
```

Windows (PowerShell / CMD):
```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

## Application Routes

| Route | Method | Access | Purpose |
|---|---|---|---|
| `/` | GET | Public | Landing page with featured books and summary stats |
| `/register` | GET, POST | Public | Member registration (normalizes email, BCrypt password) |
| `/login` | GET, POST | Public | Email-based sign in |
| `/logout` | POST | Authenticated | Sign out and invalidate session |
| `/contact` | GET, POST | Public | Public contact inquiry form |
| `/books` | GET | Public | Catalogue search (`q`) and category filter (`categoryId`) |
| `/books/{id}` | GET | Public | Book details, availability, and circulation actions |
| `/books/{id}/borrow` | POST | Authenticated | Borrow an available copy or claim a pickup hold |
| `/books/{id}/reserve` | POST | Authenticated | Hold an available copy or join the FIFO waitlist |
| `/reservations/{id}/cancel` | POST | Owner or Admin | Cancel own reservation (or any as Admin) |
| `/dashboard` | GET | Authenticated | Member dashboard (redirects Admins to `/admin`) |
| `/admin` | GET | Admin | Full administration dashboard |
| `/admin/categories` | GET, POST | Admin | List and create book categories |
| `/admin/categories/{id}/delete` | POST | Admin | Delete an unused category |
| `/admin/books/new` | GET | Admin | Add-book form |
| `/admin/books` | POST | Admin | Create book |
| `/admin/books/{id}/edit` | GET | Admin | Edit-book form |
| `/admin/books/{id}` | POST | Admin | Update book |
| `/admin/books/{id}/delete` | POST | Admin | Delete a book without loan/reservation history |
| `/admin/borrowings/{id}/return` | POST | Admin | Process return, calculate fine, promote next reservation |
| `/admin/fines/{id}/paid` | POST | Admin | Mark unpaid fine as paid with timestamp |
| `/admin/users/{id}/status` | POST | Admin | Enable or disable a member account |
| `/admin/messages/{id}/reply` | POST | Admin | Save admin reply and mark message resolved |
| `/admin/messages/{id}/status` | POST | Admin | Update contact message status (`OPEN`, `IN_PROGRESS`, `RESOLVED`) |
| `/access-denied` | GET | Public | Friendly HTTP 403 page |

## Business Rules

- **Authentication**: Email login (`usernameParameter("email")`), trimmed and lowercased, BCrypt password hashing, CSRF enabled on all state-changing forms, disabled users cannot sign in or perform actions.
- **Categories**: 12 default categories are seeded idempotently on startup (`Artificial Intelligence`, `Business`, `Competitive Exams`, `Computer Science`, `Database Systems`, `Fiction`, `History`, `Mathematics`, `Non-Fiction`, `Other`, `Programming`, `Science`). Case-insensitive duplicates are rejected; categories referenced by books cannot be deleted.
- **Books**: Unique ISBN, positive total quantity, `availableQuantity` initialized to `totalQuantity`. On edit, total quantity cannot be reduced below currently allocated (borrowed or held) copies. Books with borrowing or reservation history cannot be deleted. Cover URLs must be `http://`, `https://`, or relative `/`; missing or broken covers fall back to a clean monogram cover.
- **Borrowing**: Maximum **3** active loans per member, **14-day** loan period, no duplicate active borrow of the same book. Borrowing decrements stock exactly once (or fulfills the user's `READY_FOR_PICKUP` reservation without double-decrementing).
- **Returns & Fines**: Returns are idempotent (pessimistic lock + status check). Overdue fine is **₹5.00 per overdue day** stored as `BigDecimal` (no fine if returned on or before due date). At most one fine record per borrow record (`unique` constraint + check). Fine payments record `paidAt` and reject duplicate payment attempts.
- **Reservations**: FIFO queue ordered by `reservationDate` (`LocalDate`), `createdAt`, and `id`. No duplicate active reservation per user/book; members cannot reserve a book they already hold on loan. Available copies are held immediately as `READY_FOR_PICKUP` (expires after **2 days**); unavailable books enter `PENDING` without decrementing stock. Cancellation releases stock only if allocated and promotes the oldest eligible `PENDING` reservation (skipping disabled users). A scheduled task (`PT1M` default) expires overdue pickup holds and promotes the next pending reservation.

## Troubleshooting

- **Port 8080 already in use**: Set `SERVER_PORT=8081` in IntelliJ Environment Variables and restart.
- **MySQL Connection refused**: Confirm MySQL service is running and listening on `localhost:3306`.
- **MySQL Access denied**: Verify `DB_USERNAME` and `DB_PASSWORD` in IntelliJ Environment Variables.
- **Maven import fails**: Confirm JDK 21 is selected for both Project SDK and Maven Importer, and run **Reload All Maven Projects**.
- **Schema mismatch**: Back up your DB first, then inspect Hibernate startup logs. With `ddl-auto=update`, Hibernate adds new columns/indexes safely without dropping data.

## Verification Scope

- **Tested in this environment**: Compilation, Spring Boot application context startup, all 21 automated JUnit/MockMvc integration tests on H2 (MySQL compatibility mode), and executable JAR packaging.
- **Requires your local environment**: Connecting to a live MySQL 8.x instance and visual spot-checking in a desktop/mobile browser. Follow `MANUAL_TEST_PLAN.md` after starting the app locally.
