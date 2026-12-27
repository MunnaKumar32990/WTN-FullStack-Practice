-- Day 10 databases: one database per microservice.
-- The services also create these automatically on startup
-- (createDatabaseIfNotExist=true, ddl-auto=update); this script is
-- for setting up and checking the schema by hand.

CREATE DATABASE IF NOT EXISTS studentdb;
CREATE DATABASE IF NOT EXISTS coursedb;
CREATE DATABASE IF NOT EXISTS marksdb;

USE studentdb;
CREATE TABLE IF NOT EXISTS students (
    student_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department   VARCHAR(50)  NOT NULL,
    email        VARCHAR(150) NOT NULL,
    marks        DOUBLE       NOT NULL,
    course_id    BIGINT       NULL  -- reference only, no foreign key
);

USE coursedb;
CREATE TABLE IF NOT EXISTS courses (
    course_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    credits     INT          NOT NULL
);

USE marksdb;
CREATE TABLE IF NOT EXISTS marks (
    marks_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id     BIGINT       NOT NULL,  -- reference only
    subject        VARCHAR(100) NOT NULL,
    marks_obtained DOUBLE       NOT NULL,
    max_marks      DOUBLE       NOT NULL
);

-- Check queries after running the services
SELECT * FROM studentdb.students;
SELECT * FROM coursedb.courses;
SELECT * FROM marksdb.marks;
SELECT * FROM marksdb.marks WHERE student_id = 1;
