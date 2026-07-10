package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.command.ChangeBusStatusCommand;
import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.port.in.ChangeBusStatusUseCase;
import ma.wimoov.bus.domain.exception.BusNotFoundException;
import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.repository.BusRepository;

@Component
public class ChangeBusStatusService implements ChangeBusStatusUseCase {

    private final BusRepository busRepository;

    public ChangeBusStatusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional
    public BusView changeStatus(ChangeBusStatusCommand command) {
        Bus bus = busRepository.findById(command.id()).orElseThrow(() -> new BusNotFoundException(command.id()));
        Bus updated = busRepository.save(bus.withStatus(command.status()));
        return BusView.from(updated);
    }
}
