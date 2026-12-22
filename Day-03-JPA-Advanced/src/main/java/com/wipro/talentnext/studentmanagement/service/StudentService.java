package com.wipro.talentnext.studentmanagement.service;

import com.wipro.talentnext.studentmanagement.model.Course;
import com.wipro.talentnext.studentmanagement.model.Department;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.CourseRepository;
import com.wipro.talentnext.studentmanagement.repository.DepartmentRepository;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Day 03 operations: pagination, sorting, relationships and JPQL,
 * on top of the Day 02 CRUD basics.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository,
                          DepartmentRepository departmentRepository,
                          CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // --- Exercise 1: pagination and sorting ---

    /** Students page by page: findAll(Pageable) -> Page<Student>. */
    public Page<Student> getStudentsPage(int page, int size) {
        return studentRepository.findAll(PageRequest.of(page, size));
    }

    /** Sort students by name (A to Z). */
    public List<Student> getStudentsSortedByName() {
        return studentRepository.findAll(Sort.by(Sort.Direction.ASC, "studentName"));
    }

    /** Sort students by marks (highest first, so the topper is on top). */
    public List<Student> getStudentsSortedByMarks() {
        return studentRepository.findAll(Sort.by(Sort.Direction.DESC, "marks"));
    }

    /** Students belonging to a particular department (JPQL join). */
    public List<Student> getStudentsByDepartment(String departmentName) {
        return studentRepository.findStudentsByDepartmentName(departmentName);
    }

    // --- Exercise 3: custom JPQL queries ---

    public List<Student> getStudentsWithMarksGreaterThan(double marks) {
        return studentRepository.findStudentsWithMarksGreaterThan(marks);
    }

    public Double getAverageMarks() {
        return studentRepository.findAverageMarks();
    }

    public List<Student> getTopStudents(int limit) {
        return studentRepository.findTopStudents(PageRequest.of(0, limit));
    }

    // --- CRUD basics carried over from Day 02 ---

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long studentId) {
        return studentRepository.findById(studentId);
    }

    /**
     * Creates a student with its relationships. The department and
     * courses are resolved by name (created if new), the address is
     * saved through the One-to-One cascade.
     */
    @Transactional
    public Student createStudent(Student student) {
        student.setStudentId(null);
        if (student.getAddress() != null) {
            student.getAddress().setAddressId(null);
        }
        if (student.getDepartment() != null
                && student.getDepartment().getDepartmentName() != null) {
            Department department = departmentRepository
                    .findByDepartmentName(student.getDepartment().getDepartmentName())
                    .orElseGet(() -> departmentRepository.save(
                            new Department(student.getDepartment().getDepartmentName())));
            student.setDepartment(department);
        }
        if (student.getCourses() != null) {
            List<Course> resolved = student.getCourses().stream()
                    .map(course -> courseRepository.findByCourseName(course.getCourseName())
                            .orElseGet(() -> courseRepository.save(
                                    new Course(course.getCourseName(), course.getCredits()))))
                    .toList();
            student.setCourses(new java.util.ArrayList<>(resolved));
        }
        return studentRepository.save(student);
    }

    public boolean deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            return false;
        }
        studentRepository.deleteById(studentId);
        return true;
    }

    // --- Exercise 2: Many-to-Many enrolment ---

    /** Enrols a student in a course (adds a row to student_courses). */
    @Transactional
    public Optional<Student> enrolStudentInCourse(Long studentId, Long courseId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Course> course = courseRepository.findById(courseId);
        if (student.isEmpty() || course.isEmpty()) {
            return Optional.empty();
        }
        Student s = student.get();
        boolean alreadyEnrolled = s.getCourses().stream()
                .anyMatch(c -> c.getCourseId().equals(courseId));
        if (!alreadyEnrolled) {
            s.getCourses().add(course.get());
            studentRepository.save(s);
        }
        return Optional.of(s);
    }

    public Optional<List<Course>> getCoursesOfStudent(Long studentId) {
        return studentRepository.findById(studentId).map(Student::getCourses);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAllWithStudents();
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
}
