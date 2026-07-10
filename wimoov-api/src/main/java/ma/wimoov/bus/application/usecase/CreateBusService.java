package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.command.CreateBusCommand;
import ma.wimoov.bus.application.port.in.CreateBusUseCase;
import ma.wimoov.bus.domain.exception.BusNumberAlreadyExistsException;
import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.repository.BusRepository;
import ma.wimoov.bus.domain.valueobject.BusId;

@Component
public class CreateBusService implements CreateBusUseCase {

    private final BusRepository busRepository;

    public CreateBusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional
    public BusId create(CreateBusCommand command) {
        if (busRepository.existsByNumber(command.number())) {
            throw new BusNumberAlreadyExistsException(command.number());
        }
        Bus bus = Bus.create(BusId.newId(), command.number(), command.type(), command.description());
        return busRepository.save(bus).getId();
    }
}
