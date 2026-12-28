package com.wipro.talentnext.studentmanagement.service;

import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for student operations, backed by the database through
 * {@link StudentRepository}. Every method here maps to a Spring Data JPA
 * repository operation required on Day 02.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /** save(): inserts a new student; MySQL generates the studentId. */
    public Student createStudent(Student student) {
        if (student.getStudentId() != null
                && studentRepository.existsById(student.getStudentId())) {
            throw new IllegalStateException(
                    "Student already exists with id: " + student.getStudentId());
        }
        // Let the database generate the primary key.
        student.setStudentId(null);
        return studentRepository.save(student);
    }

    /** findAll(): returns every student in the students table. */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    /** findById(): returns the student, or empty if the id does not exist. */
    public Optional<Student> getStudentById(Long studentId) {
        return studentRepository.findById(studentId);
    }

    /** Update = findById() + save() on the existing record. */
    public Optional<Student> updateStudent(Long studentId, Student updatedStudent) {
        return studentRepository.findById(studentId).map(existing -> {
            existing.setStudentName(updatedStudent.getStudentName());
            existing.setDepartment(updatedStudent.getDepartment());
            existing.setEmail(updatedStudent.getEmail());
            existing.setMarks(updatedStudent.getMarks());
            return studentRepository.save(existing);
        });
    }

    /** deleteById(): returns false when the id does not exist. */
    public boolean deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            return false;
        }
        studentRepository.deleteById(studentId);
        return true;
    }

    /** Custom derived query: findByDepartment(). */
    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    /** Custom derived query: findByStudentName(). */
    public List<Student> getStudentsByName(String studentName) {
        return studentRepository.findByStudentName(studentName);
    }

    /** Custom derived query: findByMarksGreaterThan(). */
    public List<Student> getStudentsWithMarksGreaterThan(double marks) {
        return studentRepository.findByMarksGreaterThan(marks);
    }
}
