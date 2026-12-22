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
    void emptyListsAndEmptySearchesReturn200EmptyArray() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void sampleWalkthroughAndCrudLifecycle() throws Exception {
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

        // Read all and read by ID
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) ashaId)))
                .andExpect(jsonPath("$[0].name", is("Asha Rao")))
                .andExpect(jsonPath("$[0].email", is("asha@example.test")))
                .andExpect(jsonPath("$[0].bio", is("Teaches Java to beginners")))
                .andExpect(jsonPath("$[0].subjectTags", containsInAnyOrder("java")));

        mockMvc.perform(get("/api/profiles/{id}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) ashaId)))
                .andExpect(jsonPath("$.name", is("Asha Rao")));

        mockMvc.perform(get("/api/listings/{id}", offerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) offerId)))
                .andExpect(jsonPath("$.title", is("Java collections practice")))
                .andExpect(jsonPath("$.description", is("Beginner exercises on lists and maps")))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections")))
                .andExpect(jsonPath("$.tutorId", is((int) ashaId)));

        // Mixed-case complete-tag search
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) ashaId)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "jav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) offerId)));

        // Retrieve listing through its owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ashaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) offerId)))
                .andExpect(jsonPath("$[0].tutorId", is((int) ashaId)));
    }

    @Test
    void putReplacesFullStateAndPatchUpdatesOnlySuppliedNonNullFields() throws Exception {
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

        // PUT profile replaces all editable fields while preserving ID and allowing same email
        String putProfileBody = """
                {
                  "name": "Asha K. Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java and Spring Boot",
                  "subjectTags": ["java", "spring"]
                }
                """;
        mockMvc.perform(put("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putProfileBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) ashaId)))
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.bio", is("Teaches Java and Spring Boot")))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "spring")));

        // PATCH profile with explicit null on bio/email/subjectTags preserves those fields
        String patchProfileBody = """
                {
                  "name": "Asha Updated",
                  "email": null,
                  "bio": null,
                  "subjectTags": null
                }
                """;
        mockMvc.perform(patch("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchProfileBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) ashaId)))
                .andExpect(jsonPath("$.name", is("Asha Updated")))
                .andExpect(jsonPath("$.email", is("asha@example.test")))
                .andExpect(jsonPath("$.bio", is("Teaches Java and Spring Boot")))
                .andExpect(jsonPath("$.subjectTags", containsInAnyOrder("java", "spring")));

        // PUT listing replaces all editable fields while preserving ID
        String putOfferBody = """
                {
                  "title": "Java Streams & Collections",
                  "description": "Intermediate exercises on streams, lists, and maps",
                  "topicTags": ["collections", "streams"],
                  "tutorId": %d
                }
                """.formatted(ashaId);
        mockMvc.perform(put("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putOfferBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) offerId)))
                .andExpect(jsonPath("$.title", is("Java Streams & Collections")))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections", "streams")));

        // PATCH listing changes only title, explicit null description preserves existing description
        String patchOfferBody = """
                {
                  "title": "Java Streams Workshop",
                  "description": null
                }
                """;
        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchOfferBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) offerId)))
                .andExpect(jsonPath("$.title", is("Java Streams Workshop")))
                .andExpect(jsonPath("$.description", is("Intermediate exercises on streams, lists, and maps")))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections", "streams")))
                .andExpect(jsonPath("$.tutorId", is((int) ashaId)));
    }

    @Test
    void errorStatusesForInvalidInputMissingRecordsOwnersAndDuplicateEmails() throws Exception {
        long ashaId = createProfile("Asha Rao", "asha@example.test", "Java tutor", "[\"java\"]");
        long bobId = createProfile("Bob Lee", "bob@example.test", "SQL tutor", "[\"sql\"]");

        // Existing owner with zero listings returns 200 empty array
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", bobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Unknown owner returns 404
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 99999L))
                .andExpect(status().isNotFound());

        // Duplicate email (case-insensitive) on POST and PUT returns 409
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate",
                                  "email": "ASHA@EXAMPLE.TEST",
                                  "bio": "Duplicate email",
                                  "subjectTags": ["java"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/profiles/{id}", bobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob Lee",
                                  "email": "ASHA@EXAMPLE.TEST",
                                  "bio": "SQL tutor",
                                  "subjectTags": ["sql"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", bobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "asha@example.test"
                                }
                                """))
                .andExpect(status().isConflict());

        // Missing profile and missing listing return 404
        mockMvc.perform(get("/api/profiles/{id}", 99999L))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/{id}", 99999L))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Ghost Offer",
                                  "description": "Missing owner",
                                  "topicTags": ["java"],
                                  "tutorId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Invalid input returns 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "bio": "",
                                  "subjectTags": ["  "]
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", ashaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest());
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

        // Second application startup against the exact same file-backed H2 database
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
            JsonNode profilesJson = objectMapper.readTree(getProfiles.body());
            assertThat(profilesJson).hasSize(1);
            assertThat(profilesJson.get(0).get("id").asLong()).isEqualTo(profileId);
            assertThat(profilesJson.get(0).get("name").asText()).isEqualTo("Asha Rao");
            assertThat(profilesJson.get(0).get("email").asText()).isEqualTo("asha@example.test");
            assertThat(profilesJson.get(0).get("bio").asText()).isEqualTo("Teaches Java to beginners");
            assertThat(profilesJson.get(0).get("subjectTags").get(0).asText()).isEqualTo("java");

            HttpResponse<String> searchProfiles = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/profiles/search?tag=JAVA")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(searchProfiles.statusCode()).isEqualTo(200);
            assertThat(objectMapper.readTree(searchProfiles.body())).hasSize(1);

            HttpResponse<String> getByOwner = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/listings/by-owner/" + profileId)).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(getByOwner.statusCode()).isEqualTo(200);
            JsonNode offersJson = objectMapper.readTree(getByOwner.body());
            assertThat(offersJson).hasSize(1);
            assertThat(offersJson.get(0).get("id").asLong()).isEqualTo(offerId);
            assertThat(offersJson.get(0).get("title").asText()).isEqualTo("Java collections practice");
            assertThat(offersJson.get(0).get("description").asText()).isEqualTo("Beginner exercises on lists and maps");
            assertThat(offersJson.get(0).get("topicTags").get(0).asText()).isEqualTo("collections");
            assertThat(offersJson.get(0).get("tutorId").asLong()).isEqualTo(profileId);

            HttpResponse<String> searchListings = http.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/api/listings/search?tag=COLLECTIONS")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertThat(searchListings.statusCode()).isEqualTo(200);
            assertThat(objectMapper.readTree(searchListings.body())).hasSize(1);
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
