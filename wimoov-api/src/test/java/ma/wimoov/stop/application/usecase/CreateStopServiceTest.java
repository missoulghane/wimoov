package ma.wimoov.stop.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.application.port.out.LineLookupPort;
import ma.wimoov.stop.domain.exception.InvalidLineReferenceException;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.StopEquipment;

/**
 * Verifies the cross-feature validation: stop must not reference a line that
 * does not exist, checked via the LineLookupPort (implemented by an adapter calling
 * line's public GetLineUseCase - rule 5).
 */
@ExtendWith(MockitoExtension.class)
class CreateStopServiceTest {

    @Mock
    private StopRepository stopRepository;

    @Mock
    private LineLookupPort lineLookupPort;

    @Test
    void rejects_a_stop_referencing_an_unknown_line() {
        LineId unknownLine = LineId.newId();
        when(lineLookupPort.exists(unknownLine)).thenReturn(false);

        CreateStopService service = new CreateStopService(stopRepository, lineLookupPort);
        CreateStopCommand command = new CreateStopCommand("Central", 0, 0, Set.of(unknownLine), Set.of());

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidLineReferenceException.class);
        verify(stopRepository, never()).save(any());
    }

    @Test
    void creates_a_stop_when_all_served_lines_exist() {
        LineId line = LineId.newId();
        when(lineLookupPort.exists(line)).thenReturn(true);
        when(stopRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateStopService service = new CreateStopService(stopRepository, lineLookupPort);
        CreateStopCommand command = new CreateStopCommand("Central", 0, 0, Set.of(line), Set.of(StopEquipment.BENCH));

        service.create(command);

        verify(stopRepository).save(any());
    }
}
