# Peer Tutoring Exchange (Spring Boot Lab 02 & Lab 03)

Spring Boot REST API for a directory of peer tutors (`TutorProfile`) and their tutoring offers (`TutoringOffer`), built with Spring Web, Spring Data JPA, Jakarta Bean Validation, database-level pagination, and centralized exception handling.

- **Base package:** `edu.sst.peertutoringexchange`
- **Entry point:** `edu.sst.peertutoringexchange.PeerTutoringExchangeApplication`
- **Modules:**
  - `TutorProfile` (`/api/profiles`)
  - `TutoringOffer` (`/api/listings`)

---

## 1. Setup and Database Instructions

### Prerequisites
- Java 17+ (verified with JDK 24 targeting Java 17)
- Maven 3.9+

### Relational Database Configuration
By default, `src/main/resources/application.properties` connects to a **file-based H2 relational database** (`./data/peertutoringexchange`) so records survive application restarts without external database setup:

```properties
spring.application.name=Peer Tutoring Exchange
spring.datasource.url=jdbc:h2:file:./data/peertutoringexchange;AUTO_SERVER=TRUE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

- **H2 Console:** Available at `http://localhost:8080/h2-console` while running (JDBC URL: `jdbc:h2:file:./data/peertutoringexchange`, user `sa`, empty password).
- **Optional PostgreSQL:** The PostgreSQL JDBC driver (`org.postgresql:postgresql`) is included in `pom.xml`. To switch to PostgreSQL, replace the datasource properties in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/peer_tutoring_exchange
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Build, Test, and Run

```bash
# Run integration, validation, pagination, error-handling, and persistence tests
mvn test

# Start the application on http://localhost:8080
mvn spring-boot:run
```

---

## 2. Request Validation & DTOs

All request and response DTOs live in `edu.sst.peertutoringexchange.dto`:

- **Request DTOs:** `TutorProfileCreateRequest`, `TutorProfileReplaceRequest`, `TutorProfilePatchRequest`, `TutoringOfferCreateRequest`, `TutoringOfferReplaceRequest`, `TutoringOfferPatchRequest`
- **Response DTOs:** `TutorProfileResponse`, `TutoringOfferResponse`, `TutorProfilePageResponse`, `TutoringOfferPageResponse`, `ErrorResponse`

### Field Validation Rules
- **Tutor name / offer title:** Required, nonblank, 2 to 100 characters after trimming.
- **Contact email:** Required, valid email format, at most 254 characters (stored lowercase, unique in DB and checked case-insensitively).
- **Bio / offer description:** Required, nonblank, 5 to 1000 characters after trimming.
- **Subject / topic tags:** Array required on create/replace; 0 to 10 tags; each tag nonblank and 1 to 40 characters after trimming (trimmed and deduplicated case-insensitively).
- **Owner ID (`tutorId`):** Required on listing create/replace; positive integer.
- **Path & query parameters:**
  - `{id}` and `{ownerId}`: positive integer (`@Positive`).
  - `tag` on search endpoints: required, trimmed, nonblank, 1 to 40 characters.
  - `page`: default `0`, minimum `0`.
  - `size`: default `10`, range `1` to `100`.

### PATCH Semantics
- **Omitted fields** remain unchanged; an empty `{}` body is a valid no-op.
- **Explicit `null`** on any required field (`name`, `email`, `bio`, `subjectTags`, `title`, `description`, `topicTags`, `tutorId`) is rejected with `400 Bad Request` before any data is changed.
- Passing `[]` for `subjectTags` or `topicTags` clears all tags.

---

## 3. Database Pagination

All five collection endpoints paginate in the database via Spring Data JPA `Pageable`, sorted consistently by generated `id` ascending, with accurate `DISTINCT` count queries on tag searches:

| Route | Controller / Service Method | Return DTO |
| --- | --- | --- |
| `GET /api/profiles` | `findAll` | `TutorProfilePageResponse` |
| `GET /api/profiles/search` | `searchByTag` | `TutorProfilePageResponse` |
| `GET /api/listings` | `findAll` | `TutoringOfferPageResponse` |
| `GET /api/listings/search` | `searchByTag` | `TutoringOfferPageResponse` |
| `GET /api/listings/by-owner/{ownerId}` | `findByOwnerId` | `TutoringOfferPageResponse` |

Both page DTOs expose: `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`.
- Empty results return `200 OK` with `content: []`, `totalElements: 0`, `totalPages: 0`, `first: true`, `last: true`.
- Out-of-range pages return `200 OK` with `content: []` and accurate totals.
- Unknown `ownerId` on `/api/listings/by-owner/{ownerId}` returns `404 Not Found`.

---

## 4. Custom Exceptions & Centralized Error Handling

Custom runtime exceptions in `edu.sst.peertutoringexchange.exception`:
- `TutorProfileNotFoundException` (`404`)
- `TutoringOfferNotFoundException` (`404`)
- `DuplicateTutorProfileEmailException` (`409`)
- `InvalidRequestException` (`400`)

`GlobalExceptionHandler` (`@RestControllerAdvice`) returns a consistent `ErrorResponse` JSON (`status`, `message`, `path`, `errors`):
- `handleTutorProfileNotFound` -> `404`
- `handleTutoringOfferNotFound` -> `404`
- `handleDuplicateTutorProfileEmail` -> `409`
- `handleInvalidRequest` -> `400`
- `handleBodyValidation` (`MethodArgumentNotValidException`) -> `400` with field error details
- `handleParameterValidation` (`ConstraintViolationException`, `HandlerMethodValidationException`) -> `400` with parameter error details
- `handleMalformedRequest` (unreadable JSON body, wrong parameter type, missing required parameter/path variable) -> `400`
- Specific handlers preserve framework HTTP statuses (`405`, `415`, `406`, `404`).
- `catchAll` (`Exception`) -> logs full stack trace server-side and returns `500` with `"message": "Internal server error"` and `"errors": {}`.

---

## 5. Postman Collection & Verification Results

An updated Postman collection covering all Lab 02 & Lab 03 scenarios is located at [PeerTutoringExchange.postman_collection.json](postman/PeerTutoringExchange.postman_collection.json).

### Automated Test Summary (`mvn test`)
Executed **8 tests** (`0` failures, `0` errors, `0` skipped):
- `PeerTutoringExchangeApplicationTests` (7 tests):
  - `contextLoads`: Spring context, JPA repositories, and Hibernate schema boot cleanly.
  - `emptyListsAndEmptySearchesReturnEmptyPageDto`: verifies empty page metadata (`totalElements: 0`, `totalPages: 0`, `first: true`, `last: true`) on collection and search routes.
  - `sampleWalkthroughAndAllFivePaginatedRoutes`: verifies all 5 paginated routes, ascending ID ordering, out-of-range pages, mixed-case complete-tag search (`JaVa`, `JAVA`), existing owner with zero listings, and non-paged single-record GETs.
  - `putAndPatchRulesIncludingEmptyNoOpClearTagsAndRejectExplicitNull`: verifies `PUT` replacement, empty `{}` PATCH no-op, `[]` clearing tags, explicit `null` returning `400`, and stored data remaining unchanged after failed requests.
  - `validationErrorsAndMalformedRequestsReturnStructuredErrorResponse`: verifies invalid `POST`/`PUT`/`PATCH` bodies, invalid IDs and paging params, missing/blank search tags, malformed JSON, wrong parameter types, and preserved `405`/`415` responses.
  - `notFoundAndDuplicateEmailReturnCustomErrorResponses`: verifies `404` for missing profiles/listings/owners and `409` for case-insensitive duplicate emails across `POST`/`PUT`/`PATCH`.
  - `recordsSurviveApplicationRestartWithFileBackedH2`: verifies records persist across a full application restart against file-backed H2.
- `GlobalExceptionHandlerTest` (1 test):
  - `catchAllReturnsSafe500ErrorResponse`: simulates an unexpected `RuntimeException` and verifies the safe `500` `ErrorResponse` (`status: 500`, `message: "Internal server error"`, `errors: {}`).
