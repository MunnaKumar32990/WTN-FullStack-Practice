package com.wipro.talentnext.studentmanagement.service;

import com.wipro.talentnext.studentmanagement.dto.StudentRequest;
import com.wipro.talentnext.studentmanagement.exception.DuplicateStudentException;
import com.wipro.talentnext.studentmanagement.exception.InvalidMarksException;
import com.wipro.talentnext.studentmanagement.exception.StudentNotFoundException;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Student operations. Business-rule failures are reported by throwing
 * the custom exceptions; GlobalExceptionHandler turns them into HTTP
 * responses, so this class contains no response-building code.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    /** Throws StudentNotFoundException (404) when the id does not exist. */
    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    /**
     * Creates a student.
     *
     * @throws InvalidMarksException     if marks are outside 0-100
     * @throws DuplicateStudentException if the email is already registered
     */
    public Student createStudent(StudentRequest request) {
        validateMarks(request.getMarks());
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateStudentException(request.getEmail());
        }
        Student student = new Student(
                request.getStudentName(),
                request.getDepartment(),
                request.getEmail(),
                request.getMarks());
        return studentRepository.save(student);
    }

    /**
     * Updates a student, applying the same checks as creation.
     *
     * @throws StudentNotFoundException  if the id does not exist
     * @throws InvalidMarksException     if marks are outside 0-100
     * @throws DuplicateStudentException if another student uses the email
     */
    public Student updateStudent(Long studentId, StudentRequest request) {
        Student existing = getStudentById(studentId);
        validateMarks(request.getMarks());
        if (studentRepository.existsByEmailAndStudentIdNot(request.getEmail(), studentId)) {
            throw new DuplicateStudentException(request.getEmail());
        }
        existing.setStudentName(request.getStudentName());
        existing.setDepartment(request.getDepartment());
        existing.setEmail(request.getEmail());
        existing.setMarks(request.getMarks());
        return studentRepository.save(existing);
    }

    /** Throws StudentNotFoundException (404) when the id does not exist. */
    public void deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        studentRepository.deleteById(studentId);
    }

    /**
     * Second line of defence for the marks rule: @Valid catches bad
     * marks at the API boundary, and this check protects the service
     * when it is called from anywhere else.
     */
    private void validateMarks(Double marks) {
        if (marks == null || marks < 0 || marks > 100) {
            throw new InvalidMarksException(marks == null ? -1 : marks);
        }
    }
}
