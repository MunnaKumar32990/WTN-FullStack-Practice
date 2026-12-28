# Day 11 - Event-Driven Microservices using Apache Kafka

Student registration now publishes an event to Kafka, and the
marks-service consumes it. The services no longer need to call each
other for this: the student-service announces what happened, and any
interested service reacts in its own time.

## Workflow

```
Student Registration
        |
        v
student-service (8081) -- Kafka Producer --> student-events topic
                                                    |
                                                    v
                                          marks-service (8083)
                                          Kafka Consumer: logs the
                                          event and stores it in
                                          received_student_events
```

## Applications

| Application | Port | Database | Role |
| --- | --- | --- | --- |
| eureka-server | 8761 | - | Service registry and dashboard |
| api-gateway | 8080 | - | Single entry point, routes `/api/**` |
| student-service | 8081 | `studentdb` | Students, enrolment, **Kafka producer** |
| course-service | 8082 | `coursedb` | Courses |
| marks-service | 8083 | `marksdb` | Marks, **Kafka consumer** |

## What was added today

**Producer (student-service)**

- `spring-kafka` dependency (version managed by Spring Boot).
- `StudentRegisteredEvent` - `studentId`, `studentName`, `email`,
  `department`, `registeredAt` - sent as JSON.
- `StudentEventProducer` publishes to the `student-events` topic
  with the student id as the message key, so events for one student
  stay in order in the same partition.
- `KafkaTopicConfig` declares the topic (`student-events`,
  1 partition, 1 replica for the local broker); Spring Kafka
  creates it on startup if it does not exist.
- Publishing happens after the student is saved, on a background
  thread. If the broker is down, the failure is logged and
  registration still returns **201** - a broker problem should not
  fail a registration that already succeeded. (A production system
  would add an outbox table to guarantee eventual publishing.)

**Consumer (marks-service)**

- `spring-kafka` dependency.
- `StudentEventConsumer` with
  `@KafkaListener(topics = "student-events", groupId = "marks-service-group")`.
- Each event is displayed in the log and stored in the
  `received_student_events` table, so consumption can also be
  checked through `GET /marks/events/received`.
- Kafka delivers at least once, so the consumer is idempotent: an
  event for a student that is already stored is skipped instead of
  creating a duplicate.

## Kafka configuration

In each service's `application.properties`:

| Property | Value | Meaning |
| --- | --- | --- |
| `spring.kafka.bootstrap-servers` | `${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}` | Broker address |
| producer key/value serializer | String / JSON | Key is the student id, value is the event JSON |
| `max.block.ms` / `delivery.timeout.ms` | `2000` / `5000` | Publishing gives up quickly if the broker is down |
| `spring.kafka.consumer.group-id` | `marks-service-group` | Consumer group for the marks-service |
| `spring.kafka.consumer.auto-offset-reset` | `earliest` | A new group reads the topic from the beginning |
| consumer key/value deserializer | String / JSON | Matches the producer |
| `spring.json.trusted.packages` | `com.wipro.talentnext.*` | Packages the JSON deserializer may instantiate |

## Setting up Kafka

Option 1 - Docker (recommended):

```bash
docker compose up -d        # uses docker-compose.yml in this folder
docker compose ps           # kafka container should be running
```

Option 2 - local Kafka download: download Apache Kafka, then start
it in KRaft mode:

```bash
bin/kafka-storage.sh format -t $(bin/kafka-storage.sh random-uuid) -c config/kraft/server.properties
bin/kafka-server-start.sh config/kraft/server.properties
```

Create / check the topic by hand (the student-service also creates
it on startup):

```bash
bin/kafka-topics.sh --create --topic student-events \
  --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
bin/kafka-topics.sh --list --bootstrap-server localhost:9092
bin/kafka-topics.sh --describe --topic student-events --bootstrap-server localhost:9092
```

## Running the services

Start MySQL and Kafka first, then the applications in this order:
eureka-server, course-service, marks-service, student-service,
api-gateway last. Each application is a normal Spring Boot project:

```bash
mvn spring-boot:run   # inside each application folder
```

Database credentials come from the `DB_USERNAME` / `DB_PASSWORD`
environment variables (local defaults in `application.properties`).
The broker address can be changed with `KAFKA_BOOTSTRAP_SERVERS`.

## Trying the event flow

```bash
# Register a student - this publishes the event
curl -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Priya Nair","department":"CSE","email":"priya@example.com","marks":95.0}'

# The marks-service log shows the received event, and it is stored:
curl http://localhost:8083/marks/events/received

# The same event can be seen directly on the topic:
bin/kafka-console-consumer.sh --topic student-events \
  --from-beginning --bootstrap-server localhost:9092
```

The same requests are in
`postman/Microservices-Day11.postman_collection.json`, including
gateway (`/api/...`) versions.

## Tests

Tests use an in-memory test database; the applications themselves
use MySQL and a real Kafka broker.

- student-service: enrolment and circuit breaker tests from the
  previous days, plus producer tests - the event is published to
  `student-events` with the student id as key, a broker failure
  does not break registration, and the event JSON round-trips.
- marks-service: marks endpoint tests, plus consumer tests - a
  received event is stored, and a duplicate delivery is skipped.
- course-service, eureka-server and api-gateway tests are carried
  over from the previous days.

## Explanation points

- **Topic, partition, offset:** a topic is a named stream of
  events; it is split into partitions for parallelism, and each
  message has an offset - its position inside a partition.
- **Producer and key:** the producer sends key + value. The key
  decides the partition, so using the student id keeps one
  student's events ordered.
- **Consumer group:** consumers in one group share the partitions
  between them; different groups each get every message. The group
  also remembers how far it has read (committed offsets).
- **Asynchronous decoupling:** registration does not wait for the
  marks-service. If marks-service is down, events wait in the
  topic and are consumed when it comes back - unlike a REST call,
  which would fail immediately.
- **At-least-once delivery:** a consumer can receive the same event
  twice (for example after a restart before committing its
  offset), so consumers should be idempotent - here the stored
  student id is unique and duplicates are skipped.
- **auto-offset-reset=earliest:** a brand-new consumer group starts
  from the oldest message in the topic instead of only new ones.

## Structure

```
Day-11-Kafka-Event-Driven/
|-- eureka-server/      service registry (8761)
|-- api-gateway/        gateway (8080)
|-- student-service/    students + Kafka producer (8081)
|-- course-service/     courses (8082)
|-- marks-service/      marks + Kafka consumer (8083)
|-- database/           databases.sql
|-- docker-compose.yml  local Kafka broker
|-- postman/            Postman collection
|-- screenshots/        output screenshots
`-- README.md
```
