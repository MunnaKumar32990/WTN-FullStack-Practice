# Student update endpoint

The frontend Edit page saves with `PUT /api/students/{id}`,
which the gateway forwards to `PUT /students/{id}` on
student-service. The Day 12 student-service has no update
endpoint yet. Add these two methods and restart the service.

## StudentService

```java
public Student updateStudent(Long id, Student details) {
    Student existing = getStudentById(id);
    if (!existing.getEmail().equals(details.getEmail())
            && studentRepository.existsByEmail(details.getEmail())) {
        throw new DuplicateStudentException(details.getEmail());
    }
    existing.setStudentName(details.getStudentName());
    existing.setDepartment(details.getDepartment());
    existing.setEmail(details.getEmail());
    existing.setMarks(details.getMarks());
    return studentRepository.save(existing);
}
```

Check the existing field and repository names in your
`StudentService` and adjust if they differ. The duplicate
email check keeps the same 409 behaviour as registration.

## StudentController

```java
@Operation(summary = "Update a student")
@ApiResponses({@ApiResponse(responseCode = "200", description = "Student updated"),
        @ApiResponse(responseCode = "400", description = "Invalid student data"),
        @ApiResponse(responseCode = "404", description = "Student not found"),
        @ApiResponse(responseCode = "409", description = "Email already registered")})
@PutMapping("/{id}")
public ResponseEntity<Student> updateStudent(@PathVariable Long id,
                                             @Valid @RequestBody Student student) {
    return ResponseEntity.ok(studentService.updateStudent(id, student));
}
```

Add the `PutMapping` import. The existing exception handlers
in the controller already turn the not-found and duplicate
exceptions into 404 and 409 responses, which the frontend
shows in the form.
