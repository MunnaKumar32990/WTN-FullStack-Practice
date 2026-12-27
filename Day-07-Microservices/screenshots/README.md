# Screenshots / execution evidence

Both services running together: course-service on port 8082
(`coursedb`) and student-service on port 8081 (`studentdb`). The
full recorded output is in `api-test-output.txt`.

## Course service - GET /courses

![Course service list](01-course-service-list.svg)

## Student service - GET /students

![Student service list](02-student-service-list.svg)

## Course service - create course - 201

![Create course](03-create-course.svg)

## Student service - create student - 201

![Create student](04-create-student.svg)

## Course by id - endpoint used by the enrolment call

![Course by id](05-course-by-id.svg)

## Enrolment inter-service logic tests

![Enrolment tests](06-enrolment-tests.svg)
