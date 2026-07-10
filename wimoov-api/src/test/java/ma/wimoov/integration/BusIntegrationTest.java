package ma.wimoov.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import ma.wimoov.auth.infrastructure.security.JwtService;
import ma.wimoov.shared.domain.valueobject.EntityId;

/**
 * Full-stack: admin creates a bus line, any authenticated user can read it, a
 * regular user cannot mutate it, and the admin can delete it.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class BusIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String bearerToken(String... authorities) {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of(authorities));
    }

    @Test
    void admin_creates_a_bus_then_any_user_can_read_it_and_admin_can_delete_it() throws Exception {
        String adminToken = bearerToken("ROLE_ADMIN");
        String userToken = bearerToken("ROLE_USER");

        var createResult = mockMvc.perform(post("/api/v1/buses")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"IT-1","type":"STANDARD","description":"integration test line"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String location = createResult.getResponse().getHeader("Location");

        mockMvc.perform(get(location).header("Authorization", userToken))
                .andExpect(status().isOk());

        mockMvc.perform(delete(location).header("Authorization", userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete(location).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location).header("Authorization", userToken))
                .andExpect(status().isNotFound());
    }
}
