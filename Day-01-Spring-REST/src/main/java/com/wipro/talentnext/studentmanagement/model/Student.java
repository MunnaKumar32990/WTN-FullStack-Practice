package com.wipro.talentnext.studentmanagement.model;

import java.util.Objects;

/**
 * Student model for Day 01.
 *
 * <p>This is a plain Java class (POJO). Spring MVC uses Jackson to convert
 * between this class and JSON in REST request/response bodies. It becomes a
 * JPA entity on Day 02 when database connectivity is added.</p>
 */
public class Student {

    private Long studentId;
    private String studentName;
    private String department;
    private String email;
    private double marks;

    /** No-argument constructor required by Jackson for JSON deserialization. */
    public Student() {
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
