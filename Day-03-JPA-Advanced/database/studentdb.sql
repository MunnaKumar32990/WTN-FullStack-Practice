-- Day 03: Spring Data JPA Advanced Operations
-- Schema created by Hibernate (ddl-auto=update) for the relationships,
-- plus verification queries. The application creates studentdb
-- automatically; for a clean demo after Day 02, drop the old database
-- first so the Day 02 text column does not linger:
--   DROP DATABASE IF EXISTS studentdb;

CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS departments (
    department_id   BIGINT       NOT NULL AUTO_INCREMENT,
    department_name VARCHAR(255) NOT NULL UNIQUE,
    PRIMARY KEY (department_id)
);

CREATE TABLE IF NOT EXISTS addresses (
    address_id BIGINT       NOT NULL AUTO_INCREMENT,
    city       VARCHAR(255),
    state      VARCHAR(255),
    pin_code   VARCHAR(255),
    PRIMARY KEY (address_id)
);

CREATE TABLE IF NOT EXISTS courses (
    course_id   BIGINT       NOT NULL AUTO_INCREMENT,
    course_name VARCHAR(255) NOT NULL UNIQUE,
    credits     INT          NOT NULL,
    PRIMARY KEY (course_id)
);

CREATE TABLE IF NOT EXISTS students (
    student_id    BIGINT       NOT NULL AUTO_INCREMENT,
    student_name  VARCHAR(255) NOT NULL,
    email         VARCHAR(255),
    marks         DOUBLE       NOT NULL,
    address_id    BIGINT UNIQUE,
    department_id BIGINT,
    PRIMARY KEY (student_id),
    CONSTRAINT fk_student_address
        FOREIGN KEY (address_id) REFERENCES addresses (address_id),
    CONSTRAINT fk_student_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
);

-- Many-to-Many join table
CREATE TABLE IF NOT EXISTS student_courses (
    student_id BIGINT NOT NULL,
    course_id  BIGINT NOT NULL,
    PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_sc_student FOREIGN KEY (student_id) REFERENCES students (student_id),
    CONSTRAINT fk_sc_course  FOREIGN KEY (course_id)  REFERENCES courses (course_id)
);

-- Verification queries ------------------------------------------------

-- One-to-One + Many-to-One: student with address and department
SELECT s.student_id, s.student_name, s.marks,
       d.department_name, a.city, a.state, a.pin_code
FROM students s
LEFT JOIN departments d ON s.department_id = d.department_id
LEFT JOIN addresses a   ON s.address_id = a.address_id
ORDER BY s.student_id;

-- One-to-Many: students per department
SELECT d.department_name, COUNT(s.student_id) AS student_count
FROM departments d
LEFT JOIN students s ON s.department_id = d.department_id
GROUP BY d.department_name;

-- Many-to-Many: who is enrolled in what
SELECT s.student_name, c.course_name, c.credits
FROM student_courses sc
JOIN students s ON sc.student_id = s.student_id
JOIN courses c  ON sc.course_id = c.course_id
ORDER BY s.student_name, c.course_name;

-- Pagination equivalent (page 0, size 2) and sorting by marks
SELECT * FROM students ORDER BY student_id LIMIT 2 OFFSET 0;
SELECT student_name, marks FROM students ORDER BY marks DESC;

-- JPQL equivalents
SELECT * FROM students WHERE marks > 90 ORDER BY marks DESC;
SELECT AVG(marks) AS average_marks FROM students;
