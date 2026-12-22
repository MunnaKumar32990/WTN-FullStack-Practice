# Screenshots / execution evidence

Output of every Day 03 operation, captured by running the application
and calling the APIs in Postman order. Full recorded output is in
`api-test-output.txt`.

**Substitute output note:** the application is configured for the MySQL
database `studentdb`; this verification run used H2 in MySQL
compatibility mode because no MySQL server was available in the
verification environment. Verify the same data in your MySQL with the
queries in `../database/studentdb.sql`.

## Exercise 1 - Pagination: GET /students/page?page=0&size=2 (substitute output)

![Pagination](01-pagination.svg)

## Exercise 1 - Sort by name: GET /students/sort/name (substitute output)

![Sort by name](02-sort-by-name.svg)

## Exercise 1 - Sort by marks: GET /students/sort/marks (substitute output)

![Sort by marks](03-sort-by-marks.svg)

## Exercise 1 - Students by department: GET /students/department/CSE (substitute output)

![Students by department](04-students-by-department.svg)

## Exercise 2 - One-to-One address + Many-to-One department: GET /students/1 (substitute output)

![One-to-One address](05-one-to-one-address.svg)

## Exercise 2 - One-to-Many: GET /departments (substitute output)

![One-to-Many departments](06-one-to-many-departments.svg)

## Exercise 2 - Many-to-Many: GET /students/1/courses (substitute output)

![Many-to-Many courses](07-many-to-many-courses.svg)

## Exercise 2 - Enrol: POST /students/2/courses/2 (substitute output)

![Enrol course](08-enrol-course.svg)

## Exercise 3 - JPQL marks greater than 90 (substitute output)

![JPQL marks greater than](09-jpql-marks-greater-than.svg)

## Exercise 3 - JPQL average marks (substitute output)

![JPQL average marks](10-jpql-average-marks.svg)

## Exercise 3 - JPQL top 3 students (substitute output)

![JPQL top students](11-jpql-top-students.svg)
