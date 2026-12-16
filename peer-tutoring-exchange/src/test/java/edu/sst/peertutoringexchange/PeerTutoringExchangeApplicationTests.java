package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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
    private TutoringOfferRepository offerRepository;

    @Autowired
    private TutorProfileRepository profileRepository;

    @BeforeEach
    void cleanDatabase() {
        offerRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void fullWalkthroughAndErrorHandling() throws Exception {
        // 1. Create Asha Rao profile -> 201
        String profilePayload = """
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "subjectTags": ["java"]
                }
                """;

        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Asha Rao")))
                .andExpect(jsonPath("$.email", is("asha@example.test")))
                .andReturn();

        JsonNode profileJson = objectMapper.readTree(profileResult.getResponse().getContentAsString());
        long profileId = profileJson.get("id").asLong();

        // 2. Duplicate email (case-insensitive) -> 409
        String duplicateEmailPayload = """
                {
                  "name": "Duplicate Asha",
                  "email": "ASHA@EXAMPLE.TEST",
                  "bio": "Another tutor",
                  "subjectTags": ["spring"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailPayload))
                .andExpect(status().isConflict());

        // 3. Create TutoringOffer under Asha Rao -> 201
        String offerPayload = """
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "topicTags": ["collections"],
                  "tutorId": %d
                }
                """.formatted(profileId);

        MvcResult offerResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Java collections practice")))
                .andExpect(jsonPath("$.tutorId", is((int) profileId)))
                .andReturn();

        long offerId = objectMapper.readTree(offerResult.getResponse().getContentAsString()).get("id").asLong();

        // 4. Mixed-case tag searches -> 200
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) profileId)));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) offerId)));

        // 5. No-match search -> 200 empty array
        mockMvc.perform(get("/api/listings/search").param("tag", "rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 6. Retrieve listings by existing owner -> 200
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Java collections practice")));

        // 7. Retrieve listings by unknown owner -> 404
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 99999L))
                .andExpect(status().isNotFound());

        // 8. PATCH one field (and explicit null for another) preserves untouched fields -> 200
        String patchPayload = """
                {
                  "bio": "Teaches Core Java and Spring Boot to beginners",
                  "name": null
                }
                """;

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha Rao")))
                .andExpect(jsonPath("$.email", is("asha@example.test")))
                .andExpect(jsonPath("$.bio", is("Teaches Core Java and Spring Boot to beginners")));

        // 9. PUT replaces full editable state -> 200
        String putPayload = """
                {
                  "title": "Java Streams & Collections",
                  "description": "Intermediate exercises on lists, maps, and streams",
                  "topicTags": ["collections", "streams"],
                  "tutorId": %d
                }
                """.formatted(profileId);

        mockMvc.perform(put("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Java Streams & Collections")))
                .andExpect(jsonPath("$.topicTags", hasSize(2)));

        // 10. Invalid input -> 400
        String invalidProfile = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "bio": "",
                  "subjectTags": []
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidProfile))
                .andExpect(status().isBadRequest());

        // 11. Missing record -> 404
        mockMvc.perform(get("/api/profiles/{id}", 99999L))
                .andExpect(status().isNotFound());
    }
}
