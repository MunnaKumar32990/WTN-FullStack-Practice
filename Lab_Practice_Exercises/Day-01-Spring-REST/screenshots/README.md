# Screenshots / execution evidence

Output of every CRUD endpoint, captured by running the application and
calling the APIs in Postman order. The full recorded output (status codes
and JSON bodies) is in `api-test-output.txt`.

## GET /students - 200 OK

![GET students](01-get-students.svg)

## POST /students - 201 Created

![POST student](02-post-student.svg)

## PUT /students/3 - 200 OK

![PUT student](03-put-student.svg)

## DELETE /students/3 - 204 No Content

![DELETE student](04-delete-student.svg)
