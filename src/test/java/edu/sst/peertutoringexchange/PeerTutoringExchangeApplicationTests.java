package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PeerTutoringExchangeApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TutoringOfferRepository tutoringOfferRepository;

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        tutoringOfferRepository.deleteAll();
        tutorProfileRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void emptyListsAndEmptySearchesReturnEmptyPageDto() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(10)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void sampleWalkthroughAndAllFivePaginatedRoutes() throws Exception {
        long ashaId = createProfile(
                "Asha Rao",
                "asha@example.test",
                "Teaches Java to beginners",
                "[\"java\", \"spring\"]"
        );
        long bobId = createProfile(
                "Bob Lee",
                "bob@example.test",
                "Teaches Java and SQL basics",
                "[\"java\", \"sql\"]"
        );
        long caraId = createProfile(
                "Cara Sen",
                "cara@example.test",
                "Teaches Python data structures",
                "[\"python\"]"
        );

        long offer1Id = createOffer(
                "Java collections practice",
                "Beginner exercises on lists and maps",
                "[\"collections\", \"java\"]",
                ashaId
        );
        long offer2Id = createOffer(
                "Java streams workshop",
                "Intermediate exercises on streams and lambdas",
                "[\"streams\", \"java\"]",
                ashaId
        );
        long offer3Id = createOffer(
                "SQL joins clinic",
                "Hands-on SQL join queries for beginners",
                "[\"sql\"]",
                bobId
        );

        // 1. GET /api/profiles paginated, sorted by ID asc
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) ashaId)))
                .andExpect(jsonPath("$.content[1].id", is((int) bobId)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) caraId)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Out-of-range page returns 200 with empty content and accurate totals
        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(5)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // 2. GET /api/profiles/search?tag=JaVa
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) ashaId)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        // Partial tag does not match
        mockMvc.perform(get("/api/profiles/search").param("tag", "jav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)));

        // 3. GET /api/listings paginated
        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) offer1Id)))
                .andExpect(jsonPath("$.content[1].id", is((int) offer2Id)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)));

        // 4. GET /api/listings/search?tag=JAVA
        mockMvc.perform(get("/api/listings/search").param("tag", "JAVA").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) offer1Id)))
                .andExpect(jsonPath("$.content[1].id", is((int) offer2Id)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // 5. GET /api/listings/by-owner/{ownerId} paginated
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ashaId).param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) offer1Id)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        // Existing owner with zero listings returns 200 with empty page
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", caraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Single-record GET still returns non-paged DTO
        mockMvc.perform(get("/api/profiles/{id}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) ashaId)))
                .andExpect(jsonPath("$.name", is("Asha Rao")));

        mockMvc.perform(get("/api/listings/{id}", offer3Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) offer3Id)))
                .andExpect(jsonPath("$.tutorId", is((int) bobId)));
    }

    @Test
    void putAndPatchRulesIncludingEmptyNoOpClearTagsAndRejectExplicitNull() throws Exception {
        long ashaId = createProfile(
                "Asha Rao",
                "asha@example.test",
                "Teaches Java to beginners",
                "[\"java\"]"
        );
        long offerId = createOffer(
                "Java collections practice",
                "Beginner exercises on lists and maps",
                "[\"collections\"]",
                ashaId
        );

        // PUT replaces full editable state while preserving generated ID
        mockMvc.perform(put("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha K. Rao",
                                  "email": "asha@example.test",
                                  "bio": "Teaches Java and Spring Boot",
                                  "subjectTags": ["java", "spring"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) ashaId)))
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "spring")));

        // Empty PATCH {} is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.bio", is("Teaches Java and Spring Boot")))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "spring")));

        // PATCH with explicit null for required fields is rejected with 400 and leaves data unchanged
        mockMvc.perform(patch("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Should Not Save",
                                  "bio": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.path", is("/api/profiles/" + ashaId)))
                .andExpect(jsonPath("$.errors.bio").exists());

        // Verify stored profile was NOT modified by failed PATCH
        mockMvc.perform(get("/api/profiles/{id}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.bio", is("Teaches Java and Spring Boot")));

        // PATCH with [] clears tags while preserving omitted fields
        mockMvc.perform(patch("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "subjectTags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.subjectTags", hasSize(0)));

        // Listing PATCH: empty {} no-op, reject explicit null, clear tags with []
        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Java collections practice")));

        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Should Not Save",
                                  "description": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.description").exists());

        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "topicTags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Java collections practice")))
                .andExpect(jsonPath("$.topicTags", hasSize(0)));
    }

    @Test
    void validationErrorsAndMalformedRequestsReturnStructuredErrorResponse() throws Exception {
        long ashaId = createProfile("Asha Rao", "asha@example.test", "Teaches Java to beginners", "[\"java\"]");

        // Invalid POST profile (trimmed name too short, bad email, bio too short, >10 tags)
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " A ",
                                  "email": "not-an-email",
                                  "bio": " hi ",
                                  "subjectTags": ["1","2","3","4","5","6","7","8","9","10","11"]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.bio").exists())
                .andExpect(jsonPath("$.errors.subjectTags").exists());

        // Invalid PUT profile
        mockMvc.perform(put("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "A",
                                  "email": "asha@example.test",
                                  "bio": "Valid bio text",
                                  "subjectTags": ["   "]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.name").exists());

        // Invalid POST listing (negative tutorId, blank title)
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "   ",
                                  "description": "123",
                                  "topicTags": ["java"],
                                  "tutorId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.tutorId").exists());

        // Invalid IDs and paging parameters
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/listings/-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/listings/by-owner/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(get("/api/profiles").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.page").exists())
                .andExpect(jsonPath("$.errors.size").exists());

        mockMvc.perform(get("/api/listings").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.size").exists());

        // Missing or blank search tag
        mockMvc.perform(get("/api/profiles/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(get("/api/listings/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.tag").exists());

        // Malformed JSON body
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.path", is("/api/profiles")));

        // Wrong parameter type
        mockMvc.perform(get("/api/profiles/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.id").exists());

        // Preserved framework HTTP errors: 405 Method Not Allowed & 415 Unsupported Media Type
        mockMvc.perform(delete("/api/profiles/{id}", ashaId))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status", is(405)));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status", is(415)));
    }

    @Test
    void notFoundAndDuplicateEmailReturnCustomErrorResponses() throws Exception {
        createProfile("Asha Rao", "asha@example.test", "Teaches Java to beginners", "[\"java\"]");
        long bobId = createProfile("Bob Lee", "bob@example.test", "Teaches SQL basics", "[\"sql\"]");

        // 404 for missing profile, missing listing, unknown owner
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.path", is("/api/profiles/99999")))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.path", is("/api/listings/99999")))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.path", is("/api/listings/by-owner/99999")))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Ghost Offer",
                                  "description": "Owner does not exist in DB",
                                  "topicTags": ["java"],
                                  "tutorId": 99999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // 409 for duplicate email (case-insensitive) on POST, PUT, PATCH
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate Asha",
                                  "email": "ASHA@EXAMPLE.TEST",
                                  "bio": "Duplicate email attempt",
                                  "subjectTags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.errors.email").exists());

        mockMvc.perform(put("/api/profiles/{id}", bobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob Lee",
                                  "email": "ASHA@EXAMPLE.TEST",
                                  "bio": "Teaches SQL basics",
                                  "subjectTags": ["sql"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        mockMvc.perform(patch("/api/profiles/{id}", bobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "asha@example.test"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void recordsSurviveApplicationRestartWithFileBackedH2(@TempDir Path tempDir) throws Exception {
        String dbUrl = "jdbc:h2:file:" + tempDir.resolve("restartdb").toAbsolutePath().toString().replace("\\", "/");
        HttpClient http = HttpClient.newHttpClient();
        long profileId;
        long offerId;

        try (ConfigurableApplicationContext firstRun = SpringApplication.run(
                PeerTutoringExchangeApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + dbUrl,
                "--spring.jpa.hibernate.ddl-auto=update"
        )) {
            int port = Integer.parseInt(firstRun.getEnvironment().getProperty("local.server.port"));
            String baseUrl = "http://localhost:" + port;

            HttpResponse<String> profileResp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/profiles"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("""
                                    {
                                      "name": "Asha Rao",
                                      "email": "asha@example.test",
                                      "bio": "Teaches Java to beginners",
                                      "subjectTags": ["java"]
                                    }
                                    """))
                            .build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(profileResp.statusCode()).isEqualTo(201);
            profileId = objectMapper.readTree(profileResp.body()).get("id").asLong();

            HttpResponse<String> offerResp = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/listings"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("""
                                    {
                                      "title": "Java collections practice",
                                      "description": "Beginner exercises on lists and maps",
                                      "topicTags": ["collections"],
                                      "tutorId": %d
                                    }
                                    """.formatted(profileId)))
                            .build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(offerResp.statusCode()).isEqualTo(201);
            offerId = objectMapper.readTree(offerResp.body()).get("id").asLong();
        }

        try (ConfigurableApplicationContext secondRun = SpringApplication.run(
                PeerTutoringExchangeApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + dbUrl,
                "--spring.jpa.hibernate.ddl-auto=update"
        )) {
            int port = Integer.parseInt(secondRun.getEnvironment().getProperty("local.server.port"));
            String baseUrl = "http://localhost:" + port;

            HttpResponse<String> getProfiles = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/profiles")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(getProfiles.statusCode()).isEqualTo(200);
            JsonNode profilesPage = objectMapper.readTree(getProfiles.body());
            assertThat(profilesPage.get("totalElements").asLong()).isEqualTo(1L);
            assertThat(profilesPage.get("content").get(0).get("id").asLong()).isEqualTo(profileId);
            assertThat(profilesPage.get("content").get(0).get("email").asText()).isEqualTo("asha@example.test");

            HttpResponse<String> getByOwner = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/listings/by-owner/" + profileId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(getByOwner.statusCode()).isEqualTo(200);
            JsonNode offersPage = objectMapper.readTree(getByOwner.body());
            assertThat(offersPage.get("totalElements").asLong()).isEqualTo(1L);
            assertThat(offersPage.get("content").get(0).get("id").asLong()).isEqualTo(offerId);
            assertThat(offersPage.get("content").get(0).get("tutorId").asLong()).isEqualTo(profileId);
        }
    }

    private long createProfile(String name, String email, String bio, String tagsJson) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "email": "%s",
                  "bio": "%s",
                  "subjectTags": %s
                }
                """.formatted(name, email, bio, tagsJson);

        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private long createOffer(String title, String description, String tagsJson, long tutorId) throws Exception {
        String body = """
                {
                  "title": "%s",
                  "description": "%s",
                  "topicTags": %s,
                  "tutorId": %d
                }
                """.formatted(title, description, tagsJson, tutorId);

        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
