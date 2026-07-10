package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.stop.application.command.DeleteStopCommand;
import ma.wimoov.stop.application.port.in.DeleteStopUseCase;
import ma.wimoov.stop.domain.exception.StopNotFoundException;
import ma.wimoov.stop.domain.repository.StopRepository;

@Component
public class DeleteStopService implements DeleteStopUseCase {

    private final StopRepository stopRepository;

    public DeleteStopService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    @Override
    @Transactional
    public void delete(DeleteStopCommand command) {
        if (stopRepository.findById(command.id()).isEmpty()) {
            throw new StopNotFoundException(command.id());
        }
        stopRepository.deleteById(command.id());
    }
}
