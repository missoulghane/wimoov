package ma.wimoov.stop.web.controller;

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
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.valueobject.EntityId;
import ma.wimoov.stop.application.port.in.CreateStopUseCase;
import ma.wimoov.stop.application.port.in.DeleteStopUseCase;
import ma.wimoov.stop.application.port.in.GetStopUseCase;
import ma.wimoov.stop.application.port.in.ListStopsUseCase;
import ma.wimoov.stop.application.port.in.UpdateServedLinesUseCase;
import ma.wimoov.stop.application.port.in.UpdateStopUseCase;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.testsupport.WebSecuritySliceTestConfiguration;

@WebMvcTest(controllers = StopController.class)
@Import(WebSecuritySliceTestConfiguration.class)
class StopControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CreateStopUseCase createStopUseCase;

    @MockitoBean
    private UpdateStopUseCase updateStopUseCase;

    @MockitoBean
    private UpdateServedLinesUseCase updateServedLinesUseCase;

    @MockitoBean
    private DeleteStopUseCase deleteStopUseCase;

    @MockitoBean
    private GetStopUseCase getStopUseCase;

    @MockitoBean
    private ListStopsUseCase listStopsUseCase;

    private String bearerToken(String... authorities) {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of(authorities));
    }

    @Test
    void anonymous_cannot_list_stops() throws Exception {
        mockMvc.perform(get("/api/v1/stops")).andExpect(status().isUnauthorized());
    }

    @Test
    void any_authenticated_user_can_list_stops() throws Exception {
        when(listStopsUseCase.listStops(any())).thenReturn(Page.of(List.of(), 0, 20, 0));

        mockMvc.perform(get("/api/v1/stops").header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }

    @Test
    void regular_user_cannot_create_a_stop() throws Exception {
        mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", bearerToken("ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Central","latitude":10.0,"longitude":20.0,"servedLines":[],"equipment":[]}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_can_create_a_stop() throws Exception {
        StopId stopId = StopId.newId();
        when(createStopUseCase.create(any())).thenReturn(stopId);

        mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Central","latitude":10.0,"longitude":20.0,"servedLines":[],"equipment":["BENCH"]}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void admin_creating_a_stop_with_invalid_latitude_returns_400() throws Exception {
        mockMvc.perform(post("/api/v1/stops")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Central","latitude":200.0,"longitude":20.0,"servedLines":[],"equipment":[]}
                                """))
                .andExpect(status().isBadRequest());
    }
}
