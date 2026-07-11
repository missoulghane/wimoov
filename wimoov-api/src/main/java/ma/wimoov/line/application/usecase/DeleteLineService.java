package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.command.DeleteLineCommand;
import ma.wimoov.line.application.port.in.DeleteLineUseCase;
import ma.wimoov.line.domain.exception.LineNotFoundException;
import ma.wimoov.line.domain.repository.LineRepository;

@Component
public class DeleteLineService implements DeleteLineUseCase {

    private final LineRepository lineRepository;

    public DeleteLineService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional
    public void delete(DeleteLineCommand command) {
        if (lineRepository.findById(command.id()).isEmpty()) {
            throw new LineNotFoundException(command.id());
        }
        lineRepository.deleteById(command.id());
    }
}
