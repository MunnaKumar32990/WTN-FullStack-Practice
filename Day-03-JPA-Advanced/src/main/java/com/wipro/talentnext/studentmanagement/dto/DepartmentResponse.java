package com.wipro.talentnext.studentmanagement.dto;

import com.wipro.talentnext.studentmanagement.model.Department;
import com.wipro.talentnext.studentmanagement.model.Student;

import java.util.List;

/**
 * Department view that shows the One-to-Many side explicitly:
 * the department together with the names of its students.
 */
public record DepartmentResponse(Long departmentId, String departmentName,
                                 int studentCount, List<String> students) {

    public static DepartmentResponse from(Department department) {
        List<String> names = department.getStudents().stream()
                .map(Student::getStudentName)
                .sorted()
                .toList();
        return new DepartmentResponse(
                department.getDepartmentId(),
                department.getDepartmentName(),
                names.size(),
                names);
    }
}
