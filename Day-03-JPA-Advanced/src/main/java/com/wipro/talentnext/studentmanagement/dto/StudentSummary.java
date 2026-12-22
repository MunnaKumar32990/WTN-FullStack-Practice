package com.wipro.talentnext.studentmanagement.dto;

import com.wipro.talentnext.studentmanagement.model.Student;

/**
 * Compact view of a student used by the pagination, sorting and JPQL
 * list endpoints, so the ordering is easy to see in the output.
 * The full entity (with address, department and courses) is returned
 * by GET /students/{id}.
 */
public record StudentSummary(Long studentId, String studentName, String department,
                             String email, double marks) {

    public static StudentSummary from(Student student) {
        return new StudentSummary(
                student.getStudentId(),
                student.getStudentName(),
                student.getDepartment() == null ? null : student.getDepartment().getDepartmentName(),
                student.getEmail(),
                student.getMarks());
    }
}
