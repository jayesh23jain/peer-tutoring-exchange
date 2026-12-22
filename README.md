# Peer Tutoring Exchange (Spring Boot Lab 02)

Spring Boot REST API for a directory of peer tutors (`TutorProfile`) and their tutoring offers (`TutoringOffer`), built with Spring Web, Spring Data JPA, Jakarta Bean Validation, and a persistent relational database.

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
By default, `src/main/resources/application.properties` connects to a **file-based H2 relational database** (`./data/peertutoringexchange`) so data persists across application restarts without external database setup:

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
# Run integration and persistence tests
mvn test

# Start the application on http://localhost:8080
mvn spring-boot:run
```

---

## 2. Persistence & JPA Model

- **`TutorProfile`** (`tutor_profiles` table):
  - `id` (`Long`, auto-generated identity)
  - `name` (`String`, non-null)
  - `email` (`String`, non-null, unique; uniqueness checked case-insensitively via `findByEmailIgnoreCase`)
  - `bio` (`String`, non-null, max length 1000)
  - `subjectTags` (`Set<String>`, persisted via `@ElementCollection` in `tutor_profile_tags`)
- **`TutoringOffer`** (`tutoring_offers` table):
  - `id` (`Long`, auto-generated identity)
  - `title` (`String`, non-null)
  - `description` (`String`, non-null, max length 1000)
  - `topicTags` (`Set<String>`, persisted via `@ElementCollection` in `tutoring_offer_tags`)
  - `owner` (`TutorProfile`, `@ManyToOne(fetch = FetchType.LAZY, optional = false)` joined via `tutor_id`)

### Repository Methods
- `TutorProfileRepository`:
  - `findByEmailIgnoreCase(String email)`
  - `findDistinctByTag(@Param("tag") String tag)` — custom JPQL matching a complete tag case-insensitively (`LOWER(t) = LOWER(:tag)`) with `DISTINCT`
- `TutoringOfferRepository`:
  - `findDistinctByTag(@Param("tag") String tag)` — custom JPQL matching a complete tag case-insensitively (`LOWER(t) = LOWER(:tag)`) with `DISTINCT`
  - `findByOwner_Id(Long ownerId)` — returns listings owned by `owner.id` after the service confirms the owner profile exists

---

## 3. DTO Decisions & Update Rules

Separate DTOs live in `edu.sst.peertutoringexchange.dto`; JPA entities never cross out of the service layer:

| Resource | Create DTO | Replace DTO (`PUT`) | Patch DTO (`PATCH`) | Response DTO |
| --- | --- | --- | --- | --- |
| `TutorProfile` | `TutorProfileCreateRequest` | `TutorProfileReplaceRequest` | `TutorProfilePatchRequest` | `TutorProfileResponse` |
| `TutoringOffer` | `TutoringOfferCreateRequest` | `TutoringOfferReplaceRequest` | `TutoringOfferPatchRequest` | `TutoringOfferResponse` |

### Key Design Choices
1. **Create & Replace (`POST` / `PUT`)**:
   - Require the full editable state:
     - `TutorProfile`: `name` (`@NotBlank`), `email` (`@NotBlank`, `@Email`), `bio` (`@NotBlank`), `subjectTags` (`@NotNull`, elements `@NotBlank`).
     - `TutoringOffer`: `title` (`@NotBlank`), `description` (`@NotBlank`), `topicTags` (`@NotNull`, elements `@NotBlank`), `tutorId` (`@NotNull`, `@Positive`).
   - `PUT` replaces all editable fields while preserving the generated `id`.
   - Updating a `TutorProfile` with its own existing email (even with changed casing) succeeds; colliding with another profile's email returns `409 Conflict`.
2. **Partial Update (`PATCH`) and Explicit `null` Handling**:
   - All fields on `*PatchRequest` are optional.
   - **Explicit `null` handling:** Both omitted fields and fields explicitly set to `null` (e.g., `{"name": "Asha K. Rao", "bio": null}`) are treated as **"not supplied" and preserve the existing stored value**. This prevents accidental clearing of required fields and supports clients that serialize unset patch properties as `null`.
   - Non-null supplied fields are validated: blank strings (`""` or `"   "`), invalid emails, or collections containing blank tags return `400 Bad Request`. Passing an empty tag array (`"subjectTags": []` or `"topicTags": []`) replaces the tag list with an empty set.
3. **Tag Normalization**:
   - Tags are trimmed and deduplicated case-insensitively (preserving first-seen casing and order) before persistence.
4. **Error Statuses (Spring Boot default error handling, no global `@RestControllerAdvice`)**:
   - `201 Created`: successful `POST`
   - `200 OK`: successful `GET`, `PUT`, `PATCH` (empty lists/searches return `200` with `[]`)
   - `400 Bad Request`: invalid DTO fields, blank patch values, missing/blank `tag` search parameter, malformed JSON
   - `404 Not Found`: missing profile ID, missing listing ID, missing `tutorId` on listing create/update, or unknown `ownerId` on `/api/listings/by-owner/{ownerId}`
   - `409 Conflict`: duplicate contact email (case-insensitive) on `POST`, `PUT`, or `PATCH`

---

## 4. Endpoint Reference & Sample Walkthrough

A ready-to-import Postman collection is included at [PeerTutoringExchange.postman_collection.json](postman/PeerTutoringExchange.postman_collection.json).

### TutorProfile Endpoints (`/api/profiles`)
- `POST /api/profiles` — create profile (`201`)
- `GET /api/profiles` — list all profiles (`200`)
- `GET /api/profiles/{id}` — get profile by ID (`200` or `404`)
- `PUT /api/profiles/{id}` — replace profile (`200`, `400`, `404`, or `409`)
- `PATCH /api/profiles/{id}` — partially update profile (`200`, `400`, `404`, or `409`)
- `GET /api/profiles/search?tag={tag}` — case-insensitive complete-tag search (`200` or `400`)

### TutoringOffer Endpoints (`/api/listings`)
- `POST /api/listings` — create listing (`201`, `400`, or `404` if `tutorId` missing)
- `GET /api/listings` — list all listings (`200`)
- `GET /api/listings/{id}` — get listing by ID (`200` or `404`)
- `PUT /api/listings/{id}` — replace listing (`200`, `400`, or `404`)
- `PATCH /api/listings/{id}` — partially update listing (`200`, `400`, or `404`)
- `GET /api/listings/search?tag={tag}` — case-insensitive complete-tag search (`200` or `400`)
- `GET /api/listings/by-owner/{ownerId}` — get listings for an existing owner (`200` or `404` if owner missing)

### Sample Walkthrough (`curl`)

```bash
# 1. Create Asha Rao
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Asha Rao",
    "email": "asha@example.test",
    "bio": "Teaches Java to beginners",
    "subjectTags": ["java"]
  }'

# 2. Create Java collections practice under profile id 1
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java collections practice",
    "description": "Beginner exercises on lists and maps",
    "topicTags": ["collections"],
    "tutorId": 1
  }'

# 3. Mixed-case tag search
curl "http://localhost:8080/api/profiles/search?tag=JAVA"
curl "http://localhost:8080/api/listings/search?tag=COLLECTIONS"

# 4. Retrieve listings through owner
curl "http://localhost:8080/api/listings/by-owner/1"

# 5. Partial update (explicit null bio preserves existing bio)
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Asha K. Rao",
    "bio": null
  }'
```

---

## 5. Verification Results

Executed `PeerTutoringExchangeApplicationTests` via Maven (`6` tests, `0` failures, `0` errors, `0` skipped):
- `contextLoads`: verified Spring context, JPA repositories, and Hibernate schema initialization.
- `emptyListsAndEmptySearchesReturn200EmptyArray`: verified `200 OK` with `[]` on empty `/api/profiles`, `/api/listings`, `/api/profiles/search`, and `/api/listings/search`.
- `sampleWalkthroughAndCrudLifecycle`: verified creating Asha Rao (`201`) and `Java collections practice` (`201`), DTO responses on `GET` endpoints, mixed-case complete-tag search (`JaVa`, `COLLECTIONS`, and non-matching partial `jav`), and `/api/listings/by-owner/{ownerId}`.
- `putReplacesFullStateAndPatchUpdatesOnlySuppliedNonNullFields`: verified `PUT` full replacement while preserving generated IDs and `PATCH` partial updates preserving omitted and explicitly `null` fields.
- `errorStatusesForInvalidInputMissingRecordsOwnersAndDuplicateEmails`: verified `200 []` for an existing owner with 0 listings, `404` for unknown owners and missing records, `409` for case-insensitive duplicate emails (`POST`/`PUT`/`PATCH`), and `400` for validation failures, blank patch values, and blank/missing search tags.
- `recordsSurviveApplicationRestartWithFileBackedH2`: started the real HTTP server on a file-backed H2 database, created Asha Rao and her listing, shut down the application completely, restarted a fresh application context against the same H2 file, and verified all records and DTO fields survived the restart via HTTP `GET`, tag search, and `by-owner` requests.
