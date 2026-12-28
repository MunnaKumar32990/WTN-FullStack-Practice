-- Day 04: Exception Handling and REST API Validation
-- The students table, with the unique email constraint that backs the
-- duplicate-student check. Hibernate creates/updates this table from
-- the entity (ddl-auto=update); the script is for manual setup and
-- verification in MySQL.

CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id   BIGINT       NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(255) NOT NULL,
    department   VARCHAR(255),
    email        VARCHAR(255) NOT NULL UNIQUE,
    marks        DOUBLE       NOT NULL,
    PRIMARY KEY (student_id)
);

-- Verify the records
SELECT * FROM students;

-- The duplicate check behind DuplicateStudentException:
-- a second row with the same email violates the UNIQUE constraint.
-- SELECT email, COUNT(*) FROM students GROUP BY email HAVING COUNT(*) > 1;
