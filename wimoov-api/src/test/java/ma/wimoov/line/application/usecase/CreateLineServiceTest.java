package ma.wimoov.line.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.wimoov.line.application.command.CreateLineCommand;
import ma.wimoov.line.domain.exception.LineNumberAlreadyExistsException;
import ma.wimoov.line.domain.repository.LineRepository;
import ma.wimoov.line.domain.valueobject.LineType;

@ExtendWith(MockitoExtension.class)
class CreateLineServiceTest {

    @Mock
    private LineRepository lineRepository;

    @Test
    void rejects_a_duplicate_line_number() {
        when(lineRepository.existsByNumber("12")).thenReturn(true);

        CreateLineService service = new CreateLineService(lineRepository);
        CreateLineCommand command = new CreateLineCommand("12", LineType.STANDARD, "desc");

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(LineNumberAlreadyExistsException.class);
        verify(lineRepository, never()).save(any());
    }

    @Test
    void creates_a_line_with_a_unique_number() {
        when(lineRepository.existsByNumber("12")).thenReturn(false);
        when(lineRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateLineService service = new CreateLineService(lineRepository);
        service.create(new CreateLineCommand("12", LineType.STANDARD, "desc"));

        verify(lineRepository).save(any());
    }
}
