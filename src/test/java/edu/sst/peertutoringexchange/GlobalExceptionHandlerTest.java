package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.controller.TutorProfileController;
import edu.sst.peertutoringexchange.exception.GlobalExceptionHandler;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies {@link GlobalExceptionHandler#catchAll} returns a safe 500 response
 * without leaking internal exception details.
 */
@WebMvcTest(controllers = TutorProfileController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TutorProfileService tutorProfileService;

    @Test
    void catchAllReturnsSafe500ErrorResponse() throws Exception {
        when(tutorProfileService.findAll(anyInt(), anyInt()))
                .thenThrow(new RuntimeException("Simulated sensitive DB connection failure"));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status", is(500)))
                .andExpect(jsonPath("$.message", is("Internal server error")))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors").isEmpty());
    }
}
