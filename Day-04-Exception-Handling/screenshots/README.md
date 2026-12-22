# Screenshots / execution evidence

API output for each Day 04 case, in Postman order. The full recorded
output is in `api-test-output.txt`.

## Create valid student - POST /students - 201 Created

![Create valid student](01-create-valid-student.svg)

## Get student - GET /students/1 - 200 OK

![Get student](02-get-student.svg)

## StudentNotFoundException - GET /students/9999 - 404

![Student not found](03-student-not-found.svg)

## DuplicateStudentException - duplicate email - 409

![Duplicate student](04-duplicate-student.svg)

## Invalid marks (150) - validation - 400

![Invalid marks](05-invalid-marks.svg)

## Empty student name - @NotBlank - 400

![Empty name](06-empty-name.svg)

## Invalid email - @Email - 400

![Invalid email](07-invalid-email.svg)

## Update student - PUT /students/3 - 200 OK

![Update student](08-update-student.svg)

## Delete student - DELETE /students/3 - 204

![Delete student](09-delete-student.svg)
