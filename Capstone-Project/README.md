# Folio Library Management System

Wipro Java Full Stack capstone. Students and faculty search the catalog, reserve books and track loans. Librarians maintain records, issue reserved copies, record returns and view circulation reports. A loan lasts 14 days and incurs ₹5 per overdue day.

## Project layout

| Directory | Contents |
| --- | --- |
| frontend/public | React client, HTML, CSS, bundled libraries and licenses |
| frontend/tests | Chrome workflows and example screenshots |
| backend/services | Spring Boot application, seven service profiles, persistence and JUnit tests |
| backend/discovery | Eureka registry |
| backend/gateway | Spring Cloud Gateway and REST routing |
| backend/tests | API smoke test |
| scripts | Windows startup and Docker Compose helpers |
| local | Private runtime state, generated on startup and excluded from Git |

## Start on Windows

Use Java 21, Maven 3.9 and the MySQL 8.0 server binaries. Run the following from the repository root in PowerShell.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-local.ps1
```

The script builds missing JARs, downloads Kafka on first use and launches the processes in the background. It reuses running ports. If MySQL is installed elsewhere, pass -MysqlBin followed by the path to its bin folder. Keep local/ private and intact. It contains the dedicated database, Kafka data, credentials, process IDs and logs.

Open [Folio](http://127.0.0.1:8081) once the readiness check passes. The local librarian account is desk@library.test with password Library123! for demonstration only. Register students and faculty through the sign-up page. Use separate browser sessions for reader and librarian.

1. Search for Java Programming and reserve a copy.
2. Refresh Reservations as the librarian. Confirm the borrower and issue the book.
3. Check Loans as the student. Record the return as the librarian.
4. Verify the final availability, ₹0 early-return fine, inbox messages and report.

## Backend and deployment

Import backend/pom.xml as a Maven project. Run `mvn -f backend test` for unit tests. Build with `mvn -f backend package` while the Java processes are stopped. The services module bundles the frontend from ../frontend/public relative to the backend directory. Restart after rebuilding Java code.

The [Eureka registry](http://127.0.0.1:8761) lists the gateway and seven application processes. Each process runs its own Spring profile from the same services JAR. The Windows deployment uses MySQL on 3307 and Kafka on 9092. The services share a schema. Reservation and Issue publish library-events after commit. Notification stores each message in the reader inbox.

| Profile | HTTP port | Purpose |
| --- | --- | --- |
| auth | 8100 | BCrypt login, registration and JWT issuance |
| user | 8101 | Member profiles and librarian directory |
| book | 8102 | Catalog, categories, availability and frontend assets |
| issue | 8103 | Pickup, return and loan records |
| reservation | 8104 | Hold and cancellation |
| fine | 8105 | Fine totals and reports |
| notification | 8106 | Kafka consumer and inbox |

Open /swagger-ui/index.html or /v3/api-docs on each service port. Sign in through POST /api/auth/login and supply the returned bearer token for protected operations. Librarian privileges are required for /api/admin routes.

For an alternative Docker deployment, run scripts/distributed.ps1 with Docker Compose v2 on a clean machine. It builds the modules and generates a private .env for Compose. Use its ADMIN_PASSWORD with the desk account. Do not run both deployments on the same ports. Compose uses independent storage. The standalone JAR defaults to the optional H2 demo profile. Use the Windows startup script for MySQL and Kafka.

## Automated checks

Use Node.js 18 or newer and Google Chrome. Start the Windows deployment first. Install the browser test library once from the repository root.

```powershell
curl.exe -fsSL https://registry.npmjs.org/playwright-core/-/playwright-core-1.56.1.tgz -o local/pw.tgz
tar.exe -xf local/pw.tgz -C local
node frontend/tests/ui.mjs
```

The UI check verifies filters, search, navigation and logout without changing lending records. Run the following two tests only with sample data. They create readers and circulation history. The full browser test modifies the dates of its own test loan to simulate a three-day delay. It expects the default Windows MySQL 8.0 installation path.

```powershell
node backend/tests/smoke.mjs
node frontend/tests/browser-test.mjs
```

The project demonstrates reservation, issue and return workflows. Automatic hold expiry, payment collection and guaranteed delivery during broker failures are outside the demonstrated scope.
