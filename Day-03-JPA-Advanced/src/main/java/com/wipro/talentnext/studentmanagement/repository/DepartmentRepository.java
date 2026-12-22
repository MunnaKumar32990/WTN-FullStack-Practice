package com.wipro.talentnext.studentmanagement.repository;

import com.wipro.talentnext.studentmanagement.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByDepartmentName(String departmentName);

    /**
     * JOIN FETCH loads each department together with its students in one
     * query, so the lazy One-to-Many collection can be read safely
     * outside a transaction (no LazyInitializationException).
     */
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.students ORDER BY d.departmentName")
    List<Department> findAllWithStudents();
}
