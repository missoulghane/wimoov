package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.application.port.in.CreateStopUseCase;
import ma.wimoov.stop.application.port.out.BusLookupPort;
import ma.wimoov.stop.domain.exception.InvalidBusLineReferenceException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopId;

@Component
public class CreateStopService implements CreateStopUseCase {

    private final StopRepository stopRepository;
    private final BusLookupPort busLookupPort;

    public CreateStopService(StopRepository stopRepository, BusLookupPort busLookupPort) {
        this.stopRepository = stopRepository;
        this.busLookupPort = busLookupPort;
    }

    @Override
    @Transactional
    public StopId create(CreateStopCommand command) {
        for (BusId busId : command.servedLines()) {
            if (!busLookupPort.exists(busId)) {
                throw new InvalidBusLineReferenceException(busId);
            }
        }
        Stop stop = Stop.create(
                StopId.newId(),
                command.name(),
                new Location(command.latitude(), command.longitude()),
                command.servedLines(),
                command.equipment());
        return stopRepository.save(stop).getId();
    }
}
