package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.command.ChangeLineStatusCommand;
import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.port.in.ChangeLineStatusUseCase;
import ma.wimoov.line.domain.exception.LineNotFoundException;
import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.repository.LineRepository;

@Component
public class ChangeLineStatusService implements ChangeLineStatusUseCase {

    private final LineRepository lineRepository;

    public ChangeLineStatusService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional
    public LineView changeStatus(ChangeLineStatusCommand command) {
        Line line = lineRepository.findById(command.id()).orElseThrow(() -> new LineNotFoundException(command.id()));
        Line updated = lineRepository.save(line.withStatus(command.status()));
        return LineView.from(updated);
    }
}
