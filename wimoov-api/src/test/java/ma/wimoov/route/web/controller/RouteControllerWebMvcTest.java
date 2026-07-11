package ma.wimoov.route.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ma.wimoov.auth.infrastructure.security.JwtService;
import ma.wimoov.route.application.port.in.CreateRouteUseCase;
import ma.wimoov.route.application.port.in.DeleteRouteUseCase;
import ma.wimoov.route.application.port.in.GetRouteUseCase;
import ma.wimoov.route.application.port.in.ListRoutesUseCase;
import ma.wimoov.route.application.port.in.UpdateRouteStopsUseCase;
import ma.wimoov.route.application.port.in.UpdateRouteUseCase;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.valueobject.EntityId;
import ma.wimoov.testsupport.WebSecuritySliceTestConfiguration;

@WebMvcTest(controllers = RouteController.class)
@Import(WebSecuritySliceTestConfiguration.class)
class RouteControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CreateRouteUseCase createRouteUseCase;

    @MockitoBean
    private UpdateRouteUseCase updateRouteUseCase;

    @MockitoBean
    private UpdateRouteStopsUseCase updateRouteStopsUseCase;

    @MockitoBean
    private DeleteRouteUseCase deleteRouteUseCase;

    @MockitoBean
    private GetRouteUseCase getRouteUseCase;

    @MockitoBean
    private ListRoutesUseCase listRoutesUseCase;

    private String bearerToken(String... authorities) {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of(authorities));
    }

    @Test
    void anonymous_cannot_list_routes() throws Exception {
        mockMvc.perform(get("/api/v1/routes")).andExpect(status().isUnauthorized());
    }

    @Test
    void any_authenticated_user_can_list_routes() throws Exception {
        when(listRoutesUseCase.listRoutes(any())).thenReturn(Page.of(List.of(), 0, 20, 0));

        mockMvc.perform(get("/api/v1/routes").header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }

    @Test
    void regular_user_cannot_create_a_route() throws Exception {
        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", bearerToken("ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                                UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_can_create_a_route() throws Exception {
        RouteId routeId = RouteId.newId();
        when(createRouteUseCase.create(any())).thenReturn(routeId);

        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                                UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isCreated());
    }

    @Test
    void admin_creating_a_route_with_a_blank_direction_returns_400() throws Exception {
        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[{"stopId":"%s"},{"stopId":"%s"}]}
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                                UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void admin_creating_a_route_with_an_empty_stop_list_returns_400() throws Exception {
        mockMvc.perform(post("/api/v1/routes")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineId":"%s","direction":"Route 1","originStopId":"%s","destinationStopId":"%s",
                                 "stops":[]}
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isBadRequest());
    }
}
