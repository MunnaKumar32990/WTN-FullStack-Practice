package com.wipro.talentnext.studentmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Student JPA entity, mapped to the {@code students} table in the
 * MySQL database {@code studentdb}.
 *
 * <p>{@code @Entity} marks this class as a JPA entity, {@code @Table}
 * names the table, {@code @Id} marks the primary key and
 * {@code @GeneratedValue(IDENTITY)} lets MySQL auto-increment it.</p>
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "department")
    private String department;

    @Column(name = "email")
    private String email;

    @Column(name = "marks", nullable = false)
    private double marks;

    /** No-argument constructor required by JPA and Jackson. */
    public Student() {
    }

    public Student(String studentName, String department, String email, double marks) {
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Student(Long studentId, String studentName, String department, String email, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Student student = (Student) o;
        return Double.compare(marks, student.marks) == 0
                && Objects.equals(studentId, student.studentId)
                && Objects.equals(studentName, student.studentName)
                && Objects.equals(department, student.department)
                && Objects.equals(email, student.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, studentName, department, email, marks);
    }

    @Override
    public String toString() {
        return "Student{"
                + "studentId=" + studentId
                + ", studentName='" + studentName + '\''
                + ", department='" + department + '\''
                + ", email='" + email + '\''
                + ", marks=" + marks
                + '}';
    }
}
