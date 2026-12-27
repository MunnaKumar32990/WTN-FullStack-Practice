# Screenshots / execution evidence

Eureka server on port 8761 with student-service (8081, `studentdb`),
course-service (8082, `coursedb`) and marks-service (8083, `marksdb`)
running. The full recorded output is in `api-test-output.txt`.

## Eureka dashboard

![Eureka dashboard](01-eureka-dashboard.svg)

## Course service - GET /courses

![Course service list](02-course-service-list.svg)

## Student service - GET /students

![Student service list](03-student-service-list.svg)

## Marks service - GET /marks

![Marks service list](04-marks-service-list.svg)

## Marks service - GET /marks/student/1

![Marks by student](05-marks-by-student.svg)

## Marks service - create marks - 201

![Create marks](06-create-marks.svg)

## Service tests

![Service tests](07-service-tests.svg)
