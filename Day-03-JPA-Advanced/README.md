# Day 03 - Spring Data JPA Advanced Operations

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: pagination, sorting, entity relationships
(One-to-One, One-to-Many, Many-to-Many), custom JPQL queries.

## Exercise 1: Pagination and sorting

| Requirement | Endpoint | How it works |
| --- | --- | --- |
| Display students page by page | `GET /students/page?page=0&size=2` | `findAll(PageRequest.of(page, size))` returns a `Page` with content, page number, size, total elements and total pages |
| Sort students by name | `GET /students/sort/name` | `findAll(Sort.by(ASC, "studentName"))` |
| Sort students by marks | `GET /students/sort/marks` | `findAll(Sort.by(DESC, "marks"))` - topper first |
| Students of a particular department | `GET /students/department/{name}` | JPQL join on the department relationship |

8 students are seeded across CSE, ECE and MECH, so paging at size 2
gives 4 pages and both sorts are clearly visible.

## Exercise 2: Entity relationships

| Relationship | Mapping | Tables |
| --- | --- | --- |
| Student - Address **One-to-One** | `@OneToOne(cascade = ALL)` on `Student`, `@JoinColumn(name = "address_id")` | `students.address_id` -> `addresses` |
| Department - Students **One-to-Many** | `@OneToMany(mappedBy = "department")` on `Department`, `@ManyToOne` on `Student` | `students.department_id` -> `departments` |
| Students - Courses **Many-to-Many** | `@ManyToMany` with `@JoinTable(name = "student_courses")` | join table `student_courses(student_id, course_id)` |

Day 02's plain `department` text column becomes a real `Department`
entity with a foreign key - that change is the point of this exercise.
`@JsonIgnore` on the back-references (`Department.students`,
`Course.students`) prevents infinite JSON recursion.

Demonstrate with:

- `GET /students/1` - full student with address, department and courses
- `GET /departments` - each department with its student list (One-to-Many)
- `GET /students/1/courses` - courses of one student (Many-to-Many)
- `POST /students/2/courses/2` - enrol a student in a course
- `GET /courses` - all courses

## Exercise 3: Custom JPQL queries

`@Query` methods on `StudentRepository`. JPQL queries entities and
fields, not tables and columns; Hibernate translates to SQL.

| JPQL query | Endpoint |
| --- | --- |
| `SELECT s FROM Student s WHERE s.marks > :marks ORDER BY s.marks DESC` | `GET /students/jpql/marks/90` |
| `SELECT s FROM Student s WHERE s.department.departmentName = :name` | `GET /students/jpql/department/CSE` |
| `SELECT AVG(s.marks) FROM Student s` | `GET /students/jpql/average-marks` |
| `SELECT s FROM Student s ORDER BY s.marks DESC` + limit | `GET /students/jpql/top?limit=3` |

CRUD basics from Day 02 remain: `GET/POST /students`,
`GET/DELETE /students/{id}`. POST accepts nested department, address
and courses JSON and resolves department/courses by name.

## Project structure

```text
Day-03-JPA-Advanced/
|-- pom.xml
|-- database/studentdb.sql
|-- postman/Student-Management-Day03.postman_collection.json
|-- screenshots/
|-- src/
|   |-- main/
|   |   |-- java/com/wipro/talentnext/studentmanagement/
|   |   |   |-- StudentManagementApplication.java
|   |   |   |-- config/DataInitializer.java     (seeds 8 students)
|   |   |   |-- controller/                     (student + department/course)
|   |   |   |-- dto/                            (summary, page, department views)
|   |   |   |-- model/Student.java              (all 3 relationships)
|   |   |   |-- model/Address.java              (One-to-One)
|   |   |   |-- model/Department.java           (One-to-Many)
|   |   |   |-- model/Course.java               (Many-to-Many)
|   |   |   |-- repository/                     (JPQL @Query methods)
|   |   |   `-- service/StudentService.java
|   |   `-- resources/application.properties    (MySQL: studentdb)
|   `-- test/                                   (H2 MySQL-mode tests)
`-- README.md
```

## How to run

Prerequisites: JDK 17+, Maven, MySQL on `localhost:3306`
(`DB_USERNAME` / `DB_PASSWORD` env vars if not root/root).

```bash
cd Day-03-JPA-Advanced
mvn spring-boot:run
```

Note: if you ran Day 02 against the same `studentdb`, the old
`students.department` text column remains unused and existing rows have
no department entity. For a clean Day 03 demo, drop and recreate the
database first (`DROP DATABASE studentdb;`) - the app recreates it and
seeds the 8 students. Verification SQL for all five tables is in
[`database/studentdb.sql`](database/studentdb.sql).

```bash
curl "http://localhost:8080/students/page?page=0&size=2"
curl http://localhost:8080/students/sort/marks
curl http://localhost:8080/students/1
curl http://localhost:8080/departments
curl http://localhost:8080/students/jpql/average-marks
```

Automated tests: `mvn test` - repository tests for paging, both sorts,
all three relationships and each JPQL query, plus endpoint tests.
They run on H2 in MySQL compatibility mode so no MySQL server is needed
for the test suite; the application itself is configured for MySQL.

## Key points for explanation

- **Pagination**: `Pageable`/`PageRequest.of(page, size)`; `Page`
  carries content plus total elements/pages. Page numbers start at 0.
- **Sorting**: `Sort.by(direction, "field")` - the field is the entity
  property name, and Spring Data adds the `ORDER BY`.
- **Owning side**: the side with the foreign key owns the relationship.
  `mappedBy` on the other side says "the mapping is already defined
  over there" - no extra table or column is created for it.
- **Cascade**: `CascadeType.ALL` on Student->Address means saving or
  deleting a student saves/deletes its address too. Courses use only
  MERGE - deleting a student must not delete shared courses, and
  enrolling in an existing course must not try to re-insert it.
- **Fetch type**: `ManyToOne`/`OneToOne` are EAGER by default,
  `OneToMany`/`ManyToMany` are LAZY; here courses are EAGER so the
  student detail JSON can include them outside a transaction.
- **JPQL vs derived queries** (Day 02): derived queries parse the method
  name; JPQL is written explicitly and supports joins across
  relationships, aggregates like `AVG`, and ordering - at the cost of
  writing the query yourself.
- **Join table**: Many-to-Many cannot live in either table, so JPA
  creates `student_courses` holding pairs of foreign keys.
