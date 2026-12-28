# Folio — Library Management System

Folio is my capstone project for the Wipro TalentNext Java Full Stack programme. It is a library management system for students, faculty and librarians.

Readers can search the book catalog, reserve available copies and track their loans. Librarians can maintain book and member records, issue reserved copies, record returns and view circulation reports. A loan is issued for 14 days, with a fine of ₹5 for each overdue day.

## Features

- Book catalog with search, categories and copy availability
- Student and faculty registration and login
- Book reservation and cancellation
- Book issue and return workflows for librarians
- Loan tracking with due dates
- Overdue fine calculation and circulation reports
- Reader inbox notifications for reservation and issue updates
- Role-based access for readers and librarians
- API documentation through Swagger UI

## Tech stack

| Area | Technologies |
| --- | --- |
| Frontend | React, HTML, CSS, JavaScript |
| Backend | Java 21, Spring Boot, Spring Security, JWT, BCrypt |
| Microservices | Spring Cloud Gateway, Netflix Eureka, service profiles |
| Database | MySQL 8.0, Spring Data JPA |
| Messaging | Apache Kafka |
| Build tools | Maven 3.9, Docker Compose |
| Testing | JUnit, Playwright, API smoke tests |
| Documentation | Springdoc OpenAPI, Swagger UI |

## Architecture

The backend is split into separate services for authentication, users, books, issues, reservations, fines and notifications. Spring Cloud Gateway routes API requests to these services, and Eureka is used for service registration and discovery.

Reservation and issue events are published to Kafka after the database transaction commits. The notification service consumes these events and stores messages in the reader's inbox.

| Service | Port | Responsibility |
| --- | ---: | --- |
| Auth | 8100 | Registration, BCrypt login and JWT issuance |
| User | 8101 | Member profiles and librarian directory |
| Book | 8102 | Catalog, categories, availability and frontend assets |
| Issue | 8103 | Book pickup, return and loan records |
| Reservation | 8104 | Book holds and cancellation |
| Fine | 8105 | Fine calculation, totals and reports |
| Notification | 8106 | Kafka consumer and reader inbox |
| Eureka | 8761 | Service registry |
| Gateway | 8080 | API routing |

The seven application services run as separate Spring profiles from the services module. In the Windows setup, MySQL runs on port 3307 and Kafka on port 9092.

## Project structure

```text
Capstone-Project/
├── backend/
│   ├── services/       Spring Boot services, persistence and JUnit tests
│   ├── discovery/      Eureka registry
│   ├── gateway/        Spring Cloud Gateway
│   └── tests/          API smoke test
├── frontend/
│   ├── public/         React client, HTML, CSS and bundled libraries
│   └── tests/          Browser workflows and example screenshots
├── scripts/            Windows startup and Docker Compose helpers
├── compose.yaml        Docker Compose configuration
└── README.md
```

Runtime files such as the local database, Kafka data, credentials, process IDs and logs are generated in a `local/` directory during startup. This directory is excluded from Git and should not be committed.

## Getting started

### Requirements

- Java 21
- Maven 3.9
- MySQL 8.0
- Node.js 18 or newer for browser tests
- Google Chrome for browser tests

### Run on Windows

From the `Capstone-Project` directory in PowerShell, run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-local.ps1
```

The script builds any missing JAR files, downloads Kafka on first use and starts the required processes in the background. If MySQL is installed in a different location, pass the path to its `bin` directory with `-MysqlBin`.

After the readiness check passes, open the application at:

```text
http://127.0.0.1:8081
```

The Eureka dashboard is available at `http://127.0.0.1:8761`.

For the local demonstration, sign in with the librarian account `desk@library.test`. Students and faculty can register through the sign-up page. Use separate browser sessions when testing reader and librarian workflows at the same time.

### Run with Docker Compose

For a clean-machine deployment, use the Docker Compose helper:

```powershell
.\scripts\distributed.ps1
```

This builds the modules and generates a private `.env` file for Compose. Do not run the Windows and Docker deployments at the same time, as they use the same ports. Each deployment keeps its own storage.

## Demo workflow

1. Sign in as a student and search for **Java Programming**.
2. Reserve an available copy.
3. Sign in as the librarian and open **Reservations**.
4. Confirm the borrower and issue the book.
5. Check the loan from the student account.
6. Record the return from the librarian account.
7. Verify the updated availability, fine amount, inbox messages and circulation report.

An early return should show a fine of ₹0.

## API documentation

Each backend service exposes its OpenAPI documentation at:

```text
http://127.0.0.1:<service-port>/swagger-ui/index.html
```

The OpenAPI JSON is available at `/v3/api-docs` on the same port.

Protected APIs require a JWT. Sign in through `POST /api/auth/login` and send the returned token in the `Authorization` header:

```text
Authorization: Bearer <token>
```

Routes under `/api/admin` require librarian privileges.

## Testing

Run the backend unit tests with:

```powershell
mvn -f backend test
```

Build the backend with:

```powershell
mvn -f backend package
```

Stop the running Java processes before packaging. The services module bundles the frontend from `../frontend/public`, so restart the application after rebuilding the backend.

With the Windows deployment running, the browser UI check can be run with:

```powershell
node frontend/tests/ui.mjs
```

This checks filters, search, navigation and logout without changing lending records.

The following checks create sample readers and circulation history, so they should only be run with sample data:

```powershell
node backend/tests/smoke.mjs
node frontend/tests/browser-test.mjs
```

## Current scope

The project covers the main library workflows: catalog search, reservation, issue, return, fines, notifications and reporting.

Automatic hold expiry, online fine payment and guaranteed message delivery during broker failures are outside the current scope.

## Author

**Munna Kumar**  
B.Tech, Computer Science and Engineering (Honors), KL University
