package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.command.UpdateLineCommand;
import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.port.in.UpdateLineUseCase;
import ma.wimoov.line.domain.exception.LineNotFoundException;
import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.repository.LineRepository;

@Component
public class UpdateLineService implements UpdateLineUseCase {

    private final LineRepository lineRepository;

    public UpdateLineService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional
    public LineView update(UpdateLineCommand command) {
        Line line = lineRepository.findById(command.id()).orElseThrow(() -> new LineNotFoundException(command.id()));
        Line updated = lineRepository.save(line.withDetails(command.number(), command.type(), command.description()));
        return LineView.from(updated);
    }
}
