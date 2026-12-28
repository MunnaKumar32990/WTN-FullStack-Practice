-- Day 07: one database per microservice.
-- student-service uses studentdb, course-service uses coursedb.
-- There is no foreign key between them: students.course_id only
-- references a course owned by the course-service, validated with
-- a REST call at enrolment time.

CREATE DATABASE IF NOT EXISTS studentdb;
CREATE DATABASE IF NOT EXISTS coursedb;

USE studentdb;
CREATE TABLE IF NOT EXISTS students (
    student_id   BIGINT       NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(255) NOT NULL,
    department   VARCHAR(255),
    email        VARCHAR(255) NOT NULL UNIQUE,
    marks        DOUBLE       NOT NULL,
    course_id    BIGINT,
    PRIMARY KEY (student_id)
);

USE coursedb;
CREATE TABLE IF NOT EXISTS courses (
    course_id   BIGINT       NOT NULL AUTO_INCREMENT,
    course_name VARCHAR(255) NOT NULL UNIQUE,
    credits     INT          NOT NULL,
    PRIMARY KEY (course_id)
);

SELECT * FROM studentdb.students;
SELECT * FROM coursedb.courses;
