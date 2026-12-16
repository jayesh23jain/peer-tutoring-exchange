# Peer Tutoring Exchange (Spring Boot — Lab 02)

A Spring Boot REST API for managing tutor profiles (`TutorProfile`) and their tutoring offers (`TutoringOffer`) backed by a relational database through Spring Data JPA.

## Tech Stack
- **Java 17+**
- **Spring Boot 3.5.16** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database:** File-based H2 relational database (`./data/peertutoringexchange`) by default so records persist across restarts with zero external setup. PostgreSQL driver is also included and can be enabled in `src/main/resources/application.properties`.

## Project Structure
- `edu.sst.peertutoringexchange.PeerTutoringExchangeApplication` — Spring Boot entry point
- `edu.sst.peertutoringexchange.entity` — `TutorProfile`, `TutoringOffer`
- `edu.sst.peertutoringexchange.dto` — Create, Replace, Patch, and Response DTOs for both modules
- `edu.sst.peertutoringexchange.repository` — `TutorProfileRepository`, `TutoringOfferRepository`
- `edu.sst.peertutoringexchange.service` — `TutorProfileService`, `TutoringOfferService`
- `edu.sst.peertutoringexchange.controller` — `TutorProfileController`, `TutoringOfferController`
- `postman/PeerTutoringExchange.postman_collection.json` — Ready-to-import Postman collection

## Setup & Running Locally
1. Ensure **Java 17+** and **Maven 3.9+** are installed.
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
3. The API starts at `http://localhost:8080`.
4. (Optional) Inspect the H2 database at `http://localhost:8080/h2-console` using JDBC URL `jdbc:h2:file:./data/peertutoringexchange` and username `sa` (blank password).
5. Run automated integration tests:
   ```bash
   mvn test
   ```

### Switching to PostgreSQL (Optional)
Create a database named `peer_tutoring_exchange`, then comment out the H2 properties and uncomment the PostgreSQL section in `src/main/resources/application.properties`.

## API Endpoints

### Tutor Profiles (`/api/profiles`)
| Method | Path | Controller Method | Success Status |
|---|---|---|---|
| POST | `/api/profiles` | `create` | `201 Created` |
| GET | `/api/profiles` | `findAll` | `200 OK` |
| GET | `/api/profiles/{id}` | `findById` | `200 OK` |
| PUT | `/api/profiles/{id}` | `replace` | `200 OK` |
| PATCH | `/api/profiles/{id}` | `patch` | `200 OK` |
| GET | `/api/profiles/search?tag={tag}` | `searchByTag` | `200 OK` |

### Tutoring Offers (`/api/listings`)
| Method | Path | Controller Method | Success Status |
|---|---|---|---|
| POST | `/api/listings` | `create` | `201 Created` |
| GET | `/api/listings` | `findAll` | `200 OK` |
| GET | `/api/listings/{id}` | `findById` | `200 OK` |
| PUT | `/api/listings/{id}` | `replace` | `200 OK` |
| PATCH | `/api/listings/{id}` | `patch` | `200 OK` |
| GET | `/api/listings/search?tag={tag}` | `searchByTag` | `200 OK` |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` |

### Error Codes
- `400 Bad Request` — Bean Validation failures, blank fields on PATCH, blank search tags, or null/blank tag items.
- `404 Not Found` — Missing profile, missing listing, or unknown owner on listing creation/update/owner lookup.
- `409 Conflict` — Duplicate contact email (case-insensitive) on profile create, replace, or patch.

## DTO & Update Decisions
- Entities (`TutorProfile`, `TutoringOffer`) never cross into the controller layer; controllers accept `*CreateRequest`, `*ReplaceRequest`, or `*PatchRequest` and return `*Response`.
- **`PUT` (Replace):** Requires all editable fields (`name`, `email`, `bio`, `subjectTags` for profiles; `title`, `description`, `topicTags`, `tutorId` for listings) and preserves the generated `id`.
- **`PATCH` (Partial Update) & Explicit `null` Handling:** Both omitted JSON fields and explicit `null` values in `PatchRequest` DTOs are treated as **no-op (preserve existing value)**. Non-null fields are validated (e.g., blank strings or invalid email formats return `400 Bad Request`) before updating the entity.

## Sample Walkthrough (`curl`)

1. **Create Tutor Profile (Asha Rao)**
   ```bash
   curl -X POST http://localhost:8080/api/profiles \
     -H "Content-Type: application/json" \
     -d '{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","subjectTags":["java"]}'
   ```
2. **Create Tutoring Offer under Asha Rao (`tutorId: 1`)**
   ```bash
   curl -X POST http://localhost:8080/api/listings \
     -H "Content-Type: application/json" \
     -d '{"title":"Java collections practice","description":"Beginner exercises on lists and maps","topicTags":["collections"],"tutorId":1}'
   ```
3. **Mixed-case tag search**
   ```bash
   curl "http://localhost:8080/api/profiles/search?tag=JaVa"
   curl "http://localhost:8080/api/listings/search?tag=COLLECTIONS"
   ```
4. **Retrieve listings through their owner**
   ```bash
   curl "http://localhost:8080/api/listings/by-owner/1"
   ```
5. **PATCH a single field (preserving the rest)**
   ```bash
   curl -X PATCH http://localhost:8080/api/profiles/1 \
     -H "Content-Type: application/json" \
     -d '{"bio":"Teaches Java and Spring Boot to beginners","name":null}'
   ```

## Verification Checklist
- [x] Create, list, get by ID, replace (`PUT`), patch (`PATCH`), and tag search work for both modules.
- [x] Persistence across restart verified via file-based H2 (`./data/peertutoringexchange`).
- [x] Mixed-case tag search returns distinct matching records; non-matching search returns `[]` with `200 OK`.
- [x] Duplicate email returns `409 Conflict`; invalid input returns `400 Bad Request`; missing record or unknown owner returns `404 Not Found`.
- [x] Automated end-to-end verification passes via `mvn test` (`PeerTutoringExchangeApplicationTests`).
