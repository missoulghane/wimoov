package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.command.UpdateBusCommand;
import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.port.in.UpdateBusUseCase;
import ma.wimoov.bus.domain.exception.BusNotFoundException;
import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.repository.BusRepository;

@Component
public class UpdateBusService implements UpdateBusUseCase {

    private final BusRepository busRepository;

    public UpdateBusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional
    public BusView update(UpdateBusCommand command) {
        Bus bus = busRepository.findById(command.id()).orElseThrow(() -> new BusNotFoundException(command.id()));
        Bus updated = busRepository.save(bus.withDetails(command.number(), command.type(), command.description()));
        return BusView.from(updated);
    }
}
