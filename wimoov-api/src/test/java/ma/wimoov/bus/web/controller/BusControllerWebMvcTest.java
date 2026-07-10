package ma.wimoov.bus.web.controller;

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
import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.port.in.ChangeBusStatusUseCase;
import ma.wimoov.bus.application.port.in.CreateBusUseCase;
import ma.wimoov.bus.application.port.in.DeleteBusUseCase;
import ma.wimoov.bus.application.port.in.GetBusUseCase;
import ma.wimoov.bus.application.port.in.ListBusesUseCase;
import ma.wimoov.bus.application.port.in.UpdateBusUseCase;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.valueobject.EntityId;
import ma.wimoov.testsupport.WebSecuritySliceTestConfiguration;

@WebMvcTest(controllers = BusController.class)
@Import(WebSecuritySliceTestConfiguration.class)
class BusControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CreateBusUseCase createBusUseCase;

    @MockitoBean
    private UpdateBusUseCase updateBusUseCase;

    @MockitoBean
    private ChangeBusStatusUseCase changeBusStatusUseCase;

    @MockitoBean
    private DeleteBusUseCase deleteBusUseCase;

    @MockitoBean
    private GetBusUseCase getBusUseCase;

    @MockitoBean
    private ListBusesUseCase listBusesUseCase;

    private String bearerToken(String... authorities) {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of(authorities));
    }

    @Test
    void anonymous_cannot_list_buses() throws Exception {
        mockMvc.perform(get("/api/v1/buses")).andExpect(status().isUnauthorized());
    }

    @Test
    void any_authenticated_user_can_list_buses() throws Exception {
        when(listBusesUseCase.listBuses(any())).thenReturn(Page.of(List.of(), 0, 20, 0));

        mockMvc.perform(get("/api/v1/buses").header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }

    @Test
    void regular_user_cannot_create_a_bus() throws Exception {
        mockMvc.perform(post("/api/v1/buses")
                        .header("Authorization", bearerToken("ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"12","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_can_create_a_bus() throws Exception {
        BusId busId = BusId.newId();
        when(createBusUseCase.create(any())).thenReturn(busId);

        mockMvc.perform(post("/api/v1/buses")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"12","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void admin_creating_a_bus_with_blank_number_returns_400() throws Exception {
        mockMvc.perform(post("/api/v1/buses")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void get_by_id_returns_the_bus() throws Exception {
        BusId busId = BusId.newId();
        when(getBusUseCase.getBus(any())).thenReturn(new BusView(busId, "12", BusType.STANDARD, BusStatus.ACTIVE, "d"));

        mockMvc.perform(get("/api/v1/buses/" + busId).header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }
}
