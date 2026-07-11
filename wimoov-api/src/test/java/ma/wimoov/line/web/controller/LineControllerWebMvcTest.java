package ma.wimoov.line.web.controller;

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
import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.port.in.ChangeLineStatusUseCase;
import ma.wimoov.line.application.port.in.CreateLineUseCase;
import ma.wimoov.line.application.port.in.DeleteLineUseCase;
import ma.wimoov.line.application.port.in.GetLineUseCase;
import ma.wimoov.line.application.port.in.ListLinesUseCase;
import ma.wimoov.line.application.port.in.UpdateLineUseCase;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.valueobject.EntityId;
import ma.wimoov.testsupport.WebSecuritySliceTestConfiguration;

@WebMvcTest(controllers = LineController.class)
@Import(WebSecuritySliceTestConfiguration.class)
class LineControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CreateLineUseCase createLineUseCase;

    @MockitoBean
    private UpdateLineUseCase updateLineUseCase;

    @MockitoBean
    private ChangeLineStatusUseCase changeLineStatusUseCase;

    @MockitoBean
    private DeleteLineUseCase deleteLineUseCase;

    @MockitoBean
    private GetLineUseCase getLineUseCase;

    @MockitoBean
    private ListLinesUseCase listLinesUseCase;

    private String bearerToken(String... authorities) {
        return "Bearer " + jwtService.generateAccessToken(EntityId.of(UUID.randomUUID()), Set.of(authorities));
    }

    @Test
    void anonymous_cannot_list_lines() throws Exception {
        mockMvc.perform(get("/api/v1/lines")).andExpect(status().isUnauthorized());
    }

    @Test
    void any_authenticated_user_can_list_lines() throws Exception {
        when(listLinesUseCase.listLines(any())).thenReturn(Page.of(List.of(), 0, 20, 0));

        mockMvc.perform(get("/api/v1/lines").header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }

    @Test
    void regular_user_cannot_create_a_line() throws Exception {
        mockMvc.perform(post("/api/v1/lines")
                        .header("Authorization", bearerToken("ROLE_USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"12","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_can_create_a_line() throws Exception {
        LineId lineId = LineId.newId();
        when(createLineUseCase.create(any())).thenReturn(lineId);

        mockMvc.perform(post("/api/v1/lines")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"12","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void admin_creating_a_line_with_blank_number_returns_400() throws Exception {
        mockMvc.perform(post("/api/v1/lines")
                        .header("Authorization", bearerToken("ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"number":"","type":"STANDARD","description":"line 12"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void get_by_id_returns_the_line() throws Exception {
        LineId lineId = LineId.newId();
        when(getLineUseCase.getLine(any())).thenReturn(new LineView(lineId, "12", LineType.STANDARD, LineStatus.ACTIVE, "d"));

        mockMvc.perform(get("/api/v1/lines/" + lineId).header("Authorization", bearerToken("ROLE_USER")))
                .andExpect(status().isOk());
    }
}
