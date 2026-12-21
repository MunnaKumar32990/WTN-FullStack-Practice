# Screenshots / execution evidence

Output of every Day 02 operation, captured by running the application and
calling the APIs in Postman order. Full recorded output is in
`api-test-output.txt`. The application is configured for the MySQL
database `studentdb`; this verification run used H2 in MySQL
compatibility mode because no MySQL server was available in the
verification environment. Verify the same records in MySQL with
`SELECT * FROM students;` (see `../database/studentdb.sql`).

## GET /students — findAll() — 200 OK

![GET students](01-get-students.svg)

## POST /students — save() — 201 Created

![POST student](02-post-student.svg)

## GET /students/department/CSE — findByDepartment() — 200 OK

![Find by department](03-find-by-department.svg)

## GET /students/name/Munna Kumar — findByStudentName() — 200 OK

![Find by name](04-find-by-name.svg)

## GET /students/marks/90 — findByMarksGreaterThan() — 200 OK

![Find by marks greater than](05-find-by-marks.svg)

## PUT /students/3 — findById() + save() — 200 OK

![PUT student](06-put-student.svg)

## DELETE /students/3 — deleteById() — 204 No Content

![DELETE student](07-delete-student.svg)

## Verify records — SELECT * FROM students

![Database verification](08-database-verification.svg)
