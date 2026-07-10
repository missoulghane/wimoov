package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.command.DeleteBusCommand;
import ma.wimoov.bus.application.port.in.DeleteBusUseCase;
import ma.wimoov.bus.domain.exception.BusNotFoundException;
import ma.wimoov.bus.domain.repository.BusRepository;

@Component
public class DeleteBusService implements DeleteBusUseCase {

    private final BusRepository busRepository;

    public DeleteBusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional
    public void delete(DeleteBusCommand command) {
        if (busRepository.findById(command.id()).isEmpty()) {
            throw new BusNotFoundException(command.id());
        }
        busRepository.deleteById(command.id());
    }
}
