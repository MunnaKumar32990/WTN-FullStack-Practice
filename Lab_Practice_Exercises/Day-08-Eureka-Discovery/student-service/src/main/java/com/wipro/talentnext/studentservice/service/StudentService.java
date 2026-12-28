package com.wipro.talentnext.studentservice.service;

import com.wipro.talentnext.studentservice.client.CourseClient;
import com.wipro.talentnext.studentservice.dto.CourseDto;
import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.StudentNotFoundException;
import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseClient courseClient;

    public StudentService(StudentRepository studentRepository, CourseClient courseClient) {
        this.studentRepository = studentRepository;
        this.courseClient = courseClient;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    public Student createStudent(Student student) {
        student.setStudentId(null);
        student.setCourseId(null);
        return studentRepository.save(student);
    }

    public void deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        studentRepository.deleteById(studentId);
    }

    /**
     * Enrols a student in a course. The course is validated with a
     * REST call to the course-service, then only its id is stored
     * here - each service keeps its own data.
     */
    public EnrolmentResponse enrolStudent(Long studentId, Long courseId) {
        Student student = getStudentById(studentId);
        CourseDto course = courseClient.getCourseById(courseId);
        student.setCourseId(course.courseId());
        studentRepository.save(student);
        return new EnrolmentResponse(
                student.getStudentId(), student.getStudentName(),
                course.courseId(), course.courseName(), course.credits());
    }
}
