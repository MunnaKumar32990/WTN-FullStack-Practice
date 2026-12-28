package com.wipro.talentnext.studentmanagement.repository;

import com.wipro.talentnext.studentmanagement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Student}.
 *
 * <p>Extending {@link JpaRepository} gives ready-made CRUD methods
 * without writing any implementation: {@code save()}, {@code findAll()},
 * {@code findById()}, {@code deleteById()}, {@code count()} and more.
 * Spring Data generates the implementation at runtime.</p>
 *
 * <p>The three custom methods below are derived queries: Spring Data
 * parses the method name and generates the SQL automatically.</p>
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /** Derived query: SELECT * FROM students WHERE department = ? */
    List<Student> findByDepartment(String department);

    /** Derived query: SELECT * FROM students WHERE student_name = ? */
    List<Student> findByStudentName(String studentName);

    /** Derived query: SELECT * FROM students WHERE marks > ? */
    List<Student> findByMarksGreaterThan(double marks);
}
