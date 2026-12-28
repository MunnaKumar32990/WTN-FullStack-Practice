# Backend setup for the frontend

The Day 12 backend has no CORS configuration, so a browser
running this frontend on http://localhost:5173 will block its
calls to the gateway on http://localhost:8080. Add one of the
two options below to the Day 12 project, then restart the
backend. Option 1 is enough on its own because the frontend
only talks to the gateway.

## Option 1: CORS at the gateway (recommended)

Add the `globalcors` block from `gateway-globalcors.yml` to
`api-gateway/src/main/resources/application.yml`, under
`spring.cloud.gateway`. Restart the gateway.

## Option 2: CORS in each service

Copy `CorsConfig.java` into each service, in its `config`
package (adjust the package line), for example
`student-service/src/main/java/com/wipro/talentnext/studentservice/config/`.
This is the option to use if the frontend ever calls a
service directly on its own port (8081/8082/8083) instead of
through the gateway. Restart the services.

Only the local Vite origin is allowed. In a deployed system
the allowed origin would be the real frontend address, kept
in configuration rather than code.

## Student update endpoint

The Day 12 student-service supports create, read and delete,
but has no update endpoint, so the Edit page's
`PUT /api/students/{id}` needs the small addition in
`update-student-endpoint.md`: a `PUT /{id}` method in
`StudentController` and an `updateStudent` method in
`StudentService`. Add both, restart student-service, and the
Edit page saves through the API like every other page.
