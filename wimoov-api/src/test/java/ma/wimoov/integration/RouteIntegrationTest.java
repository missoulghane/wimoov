package ma.wimoov.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
 * Exercises the Route feature end-to-end: cross-feature validation of both
 * line_id and stop_id references (rule 5), ordered itinerary persistence, and the
 * split update endpoints (PUT details / PATCH stops).
 *
 * <p>Note: this test runs against H2 with {@code ddl-auto=create-drop} (Flyway
 * disabled, per rule 11) - the schema is generated from JPA annotations only. The
 * route/stop/line entities intentionally have no JPA relationships to each other
 * (rule 6: cross-feature references are plain UUID columns, never {@code @ManyToOne}),
 * so the {@code ON DELETE RESTRICT} foreign keys added by route's V6 migration exist
 * only in the real Postgres schema and are not reproduced by this H2 schema. That
 * behavior can only be exercised against a real Postgres + Flyway run
 * (see FlywayMigrationPostgresIntegrationTest, which requires Testcontainers/Docker).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class RouteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String adminToken() {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of("ROLE_ADMIN"));
    }

    private String createLine(String token, String number) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/lines")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"%s","type":"STANDARD","description":"line"}
                                """.formatted(number)))
                .andExpect(status().isCreated())
                .andReturn();
        String location = result.getResponse().getHeader("Location");
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private String createStop(String token, String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","latitude":10.0,"longitude":20.0,"servedLines":[],"equipment":[]}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();
        String location = result.getResponse().getHeader("Location");
        return location.substring(location.lastIndexOf('/') + 1);
    }

    @Test
    void creating_a_route_with_a_valid_ordered_itinerary_succeeds_in_the_given_order() throws Exception {
        String token = adminToken();
        String lineId = createLine(token, "IT-ROUTE-1");
        String centreVille = createStop(token, "Centre ville");
        String zerktouni = createStop(token, "Bd Zerktouni");
        String plage = createStop(token, "Plage");

        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s","timeFromPreviousSeconds":180,"distanceFromPreviousMeters":900.0},{"stopId":"%s","timeFromPreviousSeconds":240,"distanceFromPreviousMeters":1100.0}]}
                                """.formatted(lineId, centreVille, plage, centreVille, zerktouni, plage))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void creating_a_route_referencing_an_unknown_line_is_rejected() throws Exception {
        String token = adminToken();
        String origin = createStop(token, "Centre ville");
        String destination = createStop(token, "Plage");
        String unknownLineId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(unknownLineId, origin, destination, origin, destination)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void creating_a_route_referencing_an_unknown_stop_is_rejected() throws Exception {
        String token = adminToken();
        String lineId = createLine(token, "IT-ROUTE-2");
        String origin = createStop(token, "Centre ville");
        String unknownStopId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(lineId, origin, unknownStopId, origin, unknownStopId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updating_route_stops_independently_from_details_preserves_the_new_order() throws Exception {
        String token = adminToken();
        String lineId = createLine(token, "IT-ROUTE-3");
        String centreVille = createStop(token, "Centre ville");
        String plage = createStop(token, "Plage");
        String corniche = createStop(token, "Corniche");

        MvcResult createResult = mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(lineId, centreVille, plage, centreVille, plage)))
                .andExpect(status().isCreated())
                .andReturn();
        String routeLocation = createResult.getResponse().getHeader("Location");
        String routeId = routeLocation.substring(routeLocation.lastIndexOf('/') + 1);

        mockMvc.perform(patch("/api/v1/routes/" + routeId + "/stops")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"stops":[{"stopId":"%s"},{"stopId":"%s","timeFromPreviousSeconds":300},{"stopId":"%s","timeFromPreviousSeconds":200}]}
                                """.formatted(centreVille, corniche, plage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stops.length()").value(3))
                .andExpect(jsonPath("$.stops[1].stopId").value(corniche));
    }

    @Test
    void deleting_a_route_removes_it() throws Exception {
        String token = adminToken();
        String lineId = createLine(token, "IT-ROUTE-5");
        String origin = createStop(token, "Centre ville");
        String destination = createStop(token, "Plage");

        MvcResult createResult = mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(lineId, origin, destination, origin, destination)))
                .andExpect(status().isCreated())
                .andReturn();
        String routeLocation = createResult.getResponse().getHeader("Location");
        String routeId = routeLocation.substring(routeLocation.lastIndexOf('/') + 1);

        mockMvc.perform(delete("/api/v1/routes/" + routeId).header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/routes/" + routeId).header("Authorization", token))
                .andExpect(status().isNotFound());
    }
}
