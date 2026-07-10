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

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.application.port.out.BusLookupPort;
import ma.wimoov.stop.domain.exception.InvalidBusLineReferenceException;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.StopEquipment;

/**
 * Verifies the cross-feature validation: stop must not reference a bus line that
 * does not exist, checked via the BusLookupPort (implemented by an adapter calling
 * bus's public GetBusUseCase - rule 5).
 */
@ExtendWith(MockitoExtension.class)
class CreateStopServiceTest {

    @Mock
    private StopRepository stopRepository;

    @Mock
    private BusLookupPort busLookupPort;

    @Test
    void rejects_a_stop_referencing_an_unknown_bus_line() {
        BusId unknownLine = BusId.newId();
        when(busLookupPort.exists(unknownLine)).thenReturn(false);

        CreateStopService service = new CreateStopService(stopRepository, busLookupPort);
        CreateStopCommand command = new CreateStopCommand("Central", 0, 0, Set.of(unknownLine), Set.of());

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidBusLineReferenceException.class);
        verify(stopRepository, never()).save(any());
    }

    @Test
    void creates_a_stop_when_all_served_lines_exist() {
        BusId line = BusId.newId();
        when(busLookupPort.exists(line)).thenReturn(true);
        when(stopRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateStopService service = new CreateStopService(stopRepository, busLookupPort);
        CreateStopCommand command = new CreateStopCommand("Central", 0, 0, Set.of(line), Set.of(StopEquipment.BENCH));

        service.create(command);

        verify(stopRepository).save(any());
    }
}
