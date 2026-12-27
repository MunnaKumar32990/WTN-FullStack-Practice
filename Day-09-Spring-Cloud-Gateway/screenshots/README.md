# Screenshots / execution evidence

API gateway on port 8080 with eureka-server (8761), student-service
(8081, `studentdb`), course-service (8082, `coursedb`) and
marks-service (8083, `marksdb`) running. Requests through the gateway
use `/api/students`, `/api/courses` and `/api/marks`; the direct
service responses below are shown for comparison. The full recorded
output is in `api-test-output.txt`.

## API gateway - health

![Gateway health](01-gateway-health.svg)

## API gateway - configured routes

![Gateway routes](02-gateway-routes.svg)

## Student service - GET /students (direct)

![Student service list](03-student-service-list.svg)

## Course service - GET /courses (direct)

![Course service list](04-course-service-list.svg)

## Marks service - GET /marks (direct)

![Marks service list](05-marks-service-list.svg)

## Gateway route tests

![Gateway route tests](06-gateway-route-tests.svg)
