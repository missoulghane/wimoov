package ma.wimoov.bus.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.wimoov.bus.application.command.CreateBusCommand;
import ma.wimoov.bus.domain.exception.BusNumberAlreadyExistsException;
import ma.wimoov.bus.domain.repository.BusRepository;
import ma.wimoov.bus.domain.valueobject.BusType;

@ExtendWith(MockitoExtension.class)
class CreateBusServiceTest {

    @Mock
    private BusRepository busRepository;

    @Test
    void rejects_a_duplicate_bus_number() {
        when(busRepository.existsByNumber("12")).thenReturn(true);

        CreateBusService service = new CreateBusService(busRepository);
        CreateBusCommand command = new CreateBusCommand("12", BusType.STANDARD, "desc");

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(BusNumberAlreadyExistsException.class);
        verify(busRepository, never()).save(any());
    }

    @Test
    void creates_a_bus_with_a_unique_number() {
        when(busRepository.existsByNumber("12")).thenReturn(false);
        when(busRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateBusService service = new CreateBusService(busRepository);
        service.create(new CreateBusCommand("12", BusType.STANDARD, "desc"));

        verify(busRepository).save(any());
    }
}
