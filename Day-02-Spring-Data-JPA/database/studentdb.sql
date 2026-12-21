-- Day 02: Spring Data JPA and Database Connectivity
-- Database setup and verification script for MySQL.
-- The application also creates this database automatically
-- (createDatabaseIfNotExist=true) and Hibernate creates/updates the
-- students table (ddl-auto=update). Run this script to set up manually
-- or to verify the records after running the application.

CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id   BIGINT       NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(255) NOT NULL,
    department   VARCHAR(255),
    email        VARCHAR(255),
    marks        DOUBLE       NOT NULL,
    PRIMARY KEY (student_id)
);

-- Sample records (the application seeds the first two on startup
-- when the table is empty).
-- INSERT INTO students (student_name, department, email, marks) VALUES
--     ('Munna Kumar',   'CSE', 'munna@example.com',   92.5),
--     ('Ananya Sharma', 'ECE', 'ananya@example.com',  88.0),
--     ('Rahul Verma',   'CSE', 'rahul@example.com',   91.0);

-- Exercise 3: Verify the records in MySQL
SELECT * FROM students;

-- Custom repository method equivalents:
-- findByDepartment('CSE')
SELECT * FROM students WHERE department = 'CSE';

-- findByStudentName('Munna Kumar')
SELECT * FROM students WHERE student_name = 'Munna Kumar';

-- findByMarksGreaterThan(90)
SELECT * FROM students WHERE marks > 90;
