# StadiumX

StadiumX is a Java REST backend for cricket ticket reservations. Customers can browse fixtures, hold seats for ten minutes, and confirm a booking through a simulated payment. Administrators manage venues, teams, fixtures, and match inventory.

The central design decision is to sell a **seat for a specific match**. Two matches at the same stadium can sell the same physical seat independently. Two customers competing for that seat at the same match must contend for the same inventory row.

[Run with Docker](#run-with-docker) · [Run locally](#run-locally) · [API reference](#api-reference) · [Verification](#verification)

## Technology and architecture

| Area | Implementation |
| --- | --- |
| Runtime and build | Java 21, Spring Boot 4.2.0, Maven Wrapper |
| HTTP API | Spring MVC, Jakarta Validation, springdoc OpenAPI, Swagger UI |
| Persistence | MySQL 8.4, Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt, JJWT 0.12.6 |
| Development | Lombok, JUnit, Mockito, Spring Security Test, Docker Compose |

StadiumX is a layered monolith. The packages under [com.stadiumx](src/main/java/com/stadiumx) separate the following responsibilities.

- **Controllers and DTOs** accept validated requests and return HTTP responses. Mappers and service methods convert entities to response DTOs.
- **Services** enforce match eligibility, coordinate transactions, calculate prices with `BigDecimal`, and manage booking and payment transitions.
- **Repositories and entities** define database relationships, queries, and pessimistic locks. Enums represent roles and lifecycle states.
- **Security and configuration** authenticate requests and enforce route permissions. The global exception handler maps service errors to HTTP responses.

## Data model

| Relationship | Meaning |
| --- | --- |
| Stadium → sections → seats | A physical seat belongs to one section of one stadium. |
| Match → stadium, home team, away team | A fixture has a venue, two teams, a start time, and a status. |
| Match + seat → match seat | A unique `(match_id, seat_id)` pair carries the match price and availability. |
| User → bookings → booking items | Each booking belongs to one user and one match. Each item references a match seat and snapshots its price. |
| Booking → payments | A payment records its booking, amount, method, and outcome. |

A booking request uses **match-seat IDs** from the match inventory endpoint. The physical seat ID identifies a location and cannot substitute for the inventory ID.

## How reservations work

1. [BookingService](src/main/java/com/stadiumx/service/BookingService.java) accepts only a `SCHEDULED` match whose start time is strictly in the future. It rejects duplicate IDs and sorts the remaining IDs to reduce deadlock risk.
2. Within one transaction, it takes a pessimistic write lock on each requested match seat. Each must belong to the match and be `AVAILABLE`. A later validation failure rolls back earlier reservations in that request.
3. The service saves a `PENDING_PAYMENT` booking, marks the seats `RESERVED`, and sets a ten-minute deadline. The inventory constraint prevents duplicate inventory rows. The lock and state check protect against competing reservations.
4. [PaymentService](src/main/java/com/stadiumx/service/PaymentService.java) locks the booking, checks ownership, pending state, deadline, and seat status, then simulates success for `UPI`, `CARD`, or `NET_BANKING`. The amount comes from the booking. No money changes hands.

| Event | Booking | Match seat |
| --- | --- | --- |
| Hold created | `PENDING_PAYMENT` | `RESERVED` |
| Payment succeeds | `CONFIRMED` | `BOOKED` |
| Owner cancels a pending hold | `CANCELLED` | `AVAILABLE` |
| Scheduler releases an unpaid hold | `EXPIRED` | `AVAILABLE` |

[BookingExpirationService](src/main/java/com/stadiumx/service/BookingExpirationService.java) waits 60 seconds after each scan finishes before starting the next one. [BookingExpirationProcessor](src/main/java/com/stadiumx/service/BookingExpirationProcessor.java) locks and rechecks each overdue booking in a transaction, then locks and releases its seats. Payment closes at the deadline, but the seat can remain reserved until the next scan. Expired and cancelled items remain in booking history.

## Run with Docker

Use a JDK 21 installation, Docker with Compose v2 or later, and a free host port 8080. Run commands from the repository root. Examples use a POSIX shell. On Windows, use `mvnw.cmd` for Maven commands.

### Environment variables

Create the local configuration only if it is missing.

```sh
test -e .env || cp .env.example .env
```

Fill in the blank entries privately. Compose requires all three values. Avoid committing the file or sharing the output of an interpolated Compose configuration.

| Variable | Purpose |
| --- | --- |
| `DB_PASSWORD` | MySQL application account password, shared with the backend |
| `MYSQL_ROOT_PASSWORD` | MySQL initialization only. Use a separate value. |
| `JWT_SECRET` | Base64 encoding of 32 cryptographically random bytes for HS256 |
| `DB_USERNAME` | Required for local Java runs. Compose supplies `stadiumx_user`. |
| `SPRING_DATASOURCE_URL` | Optional local JDBC override. Compose connects to `jdbc:mysql://mysql:3306/stadiumx_db`. |

Use the existing credentials when reconnecting to an initialized volume. Editing initialization variables does not rotate MySQL account passwords. Exported shell variables can override Compose's `.env` values.

### Build and start

The [Dockerfile](Dockerfile) copies a prebuilt JAR. [Compose](compose.yaml) expects the image tag below. The first build skips test execution because the context test requires a separate database. Run the [full suite](#verification) before publishing changes.

```sh
docker compose config --quiet
./mvnw clean package -DskipTests
docker build -t stadiumx-backend:1.0 .
docker compose up -d
docker compose ps
curl -i http://localhost:8080/api/stadiums
```

Compose waits for the MySQL health check before starting Spring Boot. Allow the backend to finish starting. A new catalog returns HTTP 200 with an empty list. For startup diagnostics, use `docker compose logs --tail=80 backend` locally. MySQL uses the named `mysql_data` volume and has no published host port. Use `docker compose stop` to stop both services while retaining data.

## Run locally

Start a separate MySQL 8.4 server and provision a dedicated development schema and user with permission to create and update tables. The default URL is `jdbc:mysql://127.0.0.1:3306/stadiumx_db`. Hibernate uses `ddl-auto=update`. Keep the application away from shared or production databases.

Set the following variables in your IDE run configuration or shell, replacing the placeholders locally. Spring Boot does not automatically load Compose's `.env`. Stop the Compose backend first if it occupies port 8080.

```sh
export DB_USERNAME='<development-user>'
export DB_PASSWORD='<development-password>'
export JWT_SECRET='<base64-encoded-random-key>'
./mvnw spring-boot:run
```

## Authentication and first booking

Register with `name`, `email`, and `password` (at least eight characters). Registration assigns `CUSTOMER` and stores a BCrypt hash. Login accepts `email` and `password` and returns `token` and `tokenType`. Send `Authorization: Bearer <token>` on protected requests. The JWT filter verifies the signature and expiration, loads the user and current role by email, and sets the security context for that request. The default token lifetime is one hour.

A fresh database has no seeded administrator or catalog. An authorized database operator must provision an `ADMIN` account separately. Public registration cannot grant that role. An administrator creates a stadium, sections, physical seats, two teams, and a future match, then generates inventory with a positive `price`.

1. Fetch `GET /api/matches/upcoming`, then `GET /api/matches/{matchId}/seats?status=AVAILABLE`.
2. Send `POST /api/bookings` with JSON like `{"matchId": 2, "matchSeatIds": [13]}`. Replace both example IDs with values from the responses.
3. Use the returned `bookingId` to submit `POST /api/bookings/{bookingId}/payments` with `{"paymentMethod": "UPI"}`, cancel the hold, or leave it unpaid to observe expiration.
4. Check `GET /api/bookings/my` for the resulting status.

## API reference

[Swagger UI](http://localhost:8080/swagger-ui/index.html) · [OpenAPI JSON](http://localhost:8080/v3/api-docs)

All paths below are relative to `/api`. Public catalog reads require no token. Protected requests without valid authentication return 401. An authenticated customer attempting an admin action receives 403.

| Access | Method | Paths |
| --- | --- | --- |
| Public | POST | `/auth/register`, `/auth/login` |
| Public | GET | `/stadiums` (optional `city`), `/stadiums/{id}` |
| Public | GET | `/teams` (optional `country`), `/teams/{id}`, `/teams/search?name=…` |
| Public | GET | `/matches`, `/matches/{id}`, `/matches/upcoming` |
| Public | GET | `/matches/stadium/{stadiumId}`, `/matches/team/{teamId}`, `/matches/status/{status}` |
| Public | GET | `/sections/stadium/{stadiumId}`, `/seats/section/{sectionId}` |
| Public | GET | `/matches/{matchId}/seats` (optional `status`), `/matches/{matchId}/seats/count?status=AVAILABLE` (required `status`) |
| Authenticated | POST | `/bookings` |
| Authenticated | GET | `/bookings/my` |
| Owner | PATCH | `/bookings/{bookingId}/cancel` |
| Owner | POST | `/bookings/{bookingId}/payments` |
| Admin | POST | `/stadiums`, `/teams`, `/sections`, `/seats`, `/matches`, `/matches/{matchId}/seats/generate` |
| Admin | PUT, DELETE | `/stadiums/{id}`, `/teams/{id}` |
| Admin | GET | `/admin/bookings`, `/admin/bookings/{bookingId}` |

## Verification

Use a dedicated disposable MySQL schema for the full suite. The Spring context test starts the application and can update the schema. In a separate shell, set the local variables above using **test** credentials and point the suite at a pre-created test schema.

```sh
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/stadiumx_test'
./mvnw clean test
```

### Recorded results

These are observations from separate development runs. Maven runs the [repository test classes](src/test/java/com/stadiumx). The live HTTP and concurrency checks were performed separately.

| Check | Observed result |
| --- | --- |
| Maven suite after eligibility validation | 27 passed, 0 failures, 0 errors, 0 skipped |
| Earlier Docker regression | 138 HTTP requests met the expected outcomes, including intentional rejections |
| Six two-customer races | One 201 and one 400 per race. No duplicate active allocation observed in MySQL. |
| Multi-seat rollback | A valid seat followed by a missing seat left no booking or reserved seat. |
| Match eligibility | Five invalid cases returned 400. A future scheduled match returned 201. |
| Simulated payment | One successful UPI record, a confirmed booking, and two booked seats |
| Natural expiration | Release observed after about 10 minutes 45 seconds. A second customer reserved the same seat while the first booking remained expired. |

## Limitations and next steps

- The payment simulator has no provider-decline flow. Add decline handling and test its effect on pending holds.
- Two-customer races do not establish behavior under sustained contention. Add repeatable MySQL integration tests for concurrent reservations, payment versus cancellation, and expiration.
- Match times use server-local `LocalDateTime`. Define an explicit venue time-zone policy before supporting multiple time zones.
- The hold duration and scan delay are hardcoded. Externalize them and add a controlled clock for boundary tests.
- Replace automatic schema updates with versioned migrations and document a repeatable administrator bootstrap process before broader deployment.
