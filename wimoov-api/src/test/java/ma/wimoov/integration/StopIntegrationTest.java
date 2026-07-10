package ma.wimoov.integration;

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
import org.springframework.test.web.servlet.MvcResult;

import ma.wimoov.auth.infrastructure.security.JwtService;
import ma.wimoov.shared.domain.valueobject.EntityId;

/**
 * Exercises the cross-feature dependency (rule 5): stop validates served bus lines
 * via its BusLookupPort adapter, which calls bus's public GetBusUseCase.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class StopIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String adminToken() {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of("ROLE_ADMIN"));
    }

    @Test
    void creating_a_stop_referencing_an_existing_bus_line_succeeds() throws Exception {
        String token = adminToken();

        MvcResult busResult = mockMvc.perform(post("/api/v1/buses")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"IT-STOP-1","type":"STANDARD","description":"line"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String busLocation = busResult.getResponse().getHeader("Location");
        String busId = busLocation.substring(busLocation.lastIndexOf('/') + 1);

        mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Central","latitude":10.0,"longitude":20.0,"servedLines":["%s"],"equipment":["BENCH"]}
                                """.formatted(busId)))
                .andExpect(status().isCreated());
    }

    @Test
    void creating_a_stop_referencing_an_unknown_bus_line_is_rejected() throws Exception {
        String unknownBusId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Central","latitude":10.0,"longitude":20.0,"servedLines":["%s"],"equipment":[]}
                                """.formatted(unknownBusId)))
                .andExpect(status().isBadRequest());
    }
}
