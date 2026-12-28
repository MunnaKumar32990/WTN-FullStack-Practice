# Screenshots / execution evidence

API output for every Day 03 operation, in Postman order. The full
recorded output is in `api-test-output.txt`. The same data can be
checked in MySQL with the queries in `../database/studentdb.sql`.

## Exercise 1 - Pagination: GET /students/page?page=0&size=2

![Pagination](01-pagination.svg)

## Exercise 1 - Sort by name: GET /students/sort/name

![Sort by name](02-sort-by-name.svg)

## Exercise 1 - Sort by marks: GET /students/sort/marks

![Sort by marks](03-sort-by-marks.svg)

## Exercise 1 - Students by department: GET /students/department/CSE

![Students by department](04-students-by-department.svg)

## Exercise 2 - One-to-One address + Many-to-One department: GET /students/1

![One-to-One address](05-one-to-one-address.svg)

## Exercise 2 - One-to-Many: GET /departments

![One-to-Many departments](06-one-to-many-departments.svg)

## Exercise 2 - Many-to-Many: GET /students/1/courses

![Many-to-Many courses](07-many-to-many-courses.svg)

## Exercise 2 - Enrol: POST /students/2/courses/2

![Enrol course](08-enrol-course.svg)

## Exercise 3 - JPQL marks greater than 90

![JPQL marks greater than](09-jpql-marks-greater-than.svg)

## Exercise 3 - JPQL average marks

![JPQL average marks](10-jpql-average-marks.svg)

## Exercise 3 - JPQL top 3 students

![JPQL top students](11-jpql-top-students.svg)
