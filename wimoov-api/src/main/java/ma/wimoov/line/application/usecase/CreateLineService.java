package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.command.CreateLineCommand;
import ma.wimoov.line.application.port.in.CreateLineUseCase;
import ma.wimoov.line.domain.exception.LineNumberAlreadyExistsException;
import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.repository.LineRepository;
import ma.wimoov.line.domain.valueobject.LineId;

@Component
public class CreateLineService implements CreateLineUseCase {

    private final LineRepository lineRepository;

    public CreateLineService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional
    public LineId create(CreateLineCommand command) {
        if (lineRepository.existsByNumber(command.number())) {
            throw new LineNumberAlreadyExistsException(command.number());
        }
        Line line = Line.create(LineId.newId(), command.number(), command.type(), command.description());
        return lineRepository.save(line).getId();
    }
}
