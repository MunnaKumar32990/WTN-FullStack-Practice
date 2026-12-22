package com.wipro.talentnext.studentmanagement.repository;

import com.wipro.talentnext.studentmanagement.model.Student;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Student repository for Day 03.
 *
 * <p>Pagination and sorting come from {@link JpaRepository} itself:
 * {@code findAll(Pageable)} returns one page of students and
 * {@code findAll(Sort)} returns them in sorted order - no code needed.</p>
 *
 * <p>Exercise 3 adds custom <b>JPQL</b> queries with {@code @Query}.
 * JPQL works on entities and fields (Student, s.marks), not tables and
 * columns; Hibernate translates it to SQL for the database.</p>
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /** JPQL: students whose marks are above the given value, best first. */
    @Query("SELECT s FROM Student s WHERE s.marks > :marks ORDER BY s.marks DESC")
    List<Student> findStudentsWithMarksGreaterThan(@Param("marks") double marks);

    /** JPQL with a join across the Many-to-One relationship. */
    @Query("SELECT s FROM Student s WHERE s.department.departmentName = :departmentName "
            + "ORDER BY s.studentName ASC")
    List<Student> findStudentsByDepartmentName(@Param("departmentName") String departmentName);

    /** JPQL aggregate function. */
    @Query("SELECT AVG(s.marks) FROM Student s")
    Double findAverageMarks();

    /** JPQL ordering combined with a Pageable limit (top N students). */
    @Query("SELECT s FROM Student s ORDER BY s.marks DESC")
    List<Student> findTopStudents(Pageable pageable);
}
