package com.wipro.talentnext.studentmanagement.service;

import com.wipro.talentnext.studentmanagement.model.Student;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Business logic for student CRUD operations.
 *
 * <p>Day 01 covers REST fundamentals only, so students are stored in an
 * in-memory, thread-safe map instead of a database. Day 02 replaces this
 * storage with Spring Data JPA and MySQL. Data is therefore reset every
 * time the application restarts.</p>
 */
@Service
public class StudentService {

    private final ConcurrentMap<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(3);

    public StudentService() {
        // Sample records so GET /students shows output immediately.
        students.put(1L, new Student(1L, "Munna Kumar", "CSE", "munna@example.com", 92.5));
        students.put(2L, new Student(2L, "Ananya Sharma", "ECE", "ananya@example.com", 88.0));
    }

    /** Returns all students sorted by studentId. */
    public List<Student> getAllStudents() {
        return students.values().stream()
                .sorted(Comparator.comparing(Student::getStudentId))
                .toList();
    }

    /** Returns the student with the given id, or empty if it does not exist. */
    public Optional<Student> getStudentById(Long studentId) {
        return Optional.ofNullable(students.get(studentId));
    }

    /**
     * Creates a student. If no studentId is supplied (null or 0), the next
     * available id is generated.
     *
     * @throws IllegalStateException if a student with the same id already exists
     */
    public Student createStudent(Student student) {
        if (student.getStudentId() == null || student.getStudentId() == 0L) {
            student.setStudentId(nextId.getAndIncrement());
        } else {
            // Keep generated ids ahead of any explicitly supplied id.
            nextId.accumulateAndGet(student.getStudentId() + 1, Math::max);
        }
        Student existing = students.putIfAbsent(student.getStudentId(), student);
        if (existing != null) {
            throw new IllegalStateException(
                    "Student already exists with id: " + student.getStudentId());
        }
        return student;
    }

    /**
     * Replaces the student with the given id. The id in the URL always wins
     * over any id in the request body.
     *
     * @return the updated student, or empty if the id does not exist
     */
    public Optional<Student> updateStudent(Long studentId, Student updatedStudent) {
        updatedStudent.setStudentId(studentId);
        Student result = students.computeIfPresent(studentId, (id, existing) -> updatedStudent);
        return Optional.ofNullable(result);
    }

    /**
     * Deletes the student with the given id.
     *
     * @return true if a student was deleted, false if the id does not exist
     */
    public boolean deleteStudent(Long studentId) {
        return students.remove(studentId) != null;
    }
}
