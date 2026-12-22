package com.wipro.talentnext.studentmanagement.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Student entity with all three Day 03 relationships:
 *
 * <ul>
 *   <li><b>One-to-One</b> with {@link Address} - foreign key
 *       {@code address_id} on the students table, cascade ALL so the
 *       address is saved/deleted together with the student.</li>
 *   <li><b>Many-to-One</b> to {@link Department} (Department has
 *       One-to-Many students) - foreign key {@code department_id}.</li>
 *   <li><b>Many-to-Many</b> with {@link Course} through the join table
 *       {@code student_courses}.</li>
 * </ul>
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

    @Column(name = "email")
    private String email;

    @Column(name = "marks", nullable = false)
    private double marks;

    /** One-to-One: one student has one address. */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id", referencedColumnName = "address_id", unique = true)
    private Address address;

    /** Many-to-One: many students belong to one department. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", referencedColumnName = "department_id")
    private Department department;

    /** Many-to-Many: students enrol in many courses via a join table. */
    @ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.EAGER)
    @JoinTable(
            name = "student_courses",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    private List<Course> courses = new ArrayList<>();

    public Student() {
    }

    public Student(String studentName, String email, double marks,
                   Department department, Address address) {
        this.studentName = studentName;
        this.email = email;
        this.marks = marks;
        this.department = department;
        this.address = address;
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

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    @Override
    public String toString() {
        return "Student{studentId=" + studentId
                + ", studentName='" + studentName + '\''
                + ", email='" + email + '\''
                + ", marks=" + marks
                + ", department=" + (department == null ? null : department.getDepartmentName())
                + '}';
    }
}
