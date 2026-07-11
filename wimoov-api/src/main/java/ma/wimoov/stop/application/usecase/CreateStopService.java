package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.application.port.in.CreateStopUseCase;
import ma.wimoov.stop.application.port.out.LineLookupPort;
import ma.wimoov.stop.domain.exception.InvalidLineReferenceException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopId;

@Component
public class CreateStopService implements CreateStopUseCase {

    private final StopRepository stopRepository;
    private final LineLookupPort lineLookupPort;

    public CreateStopService(StopRepository stopRepository, LineLookupPort lineLookupPort) {
        this.stopRepository = stopRepository;
        this.lineLookupPort = lineLookupPort;
    }

    @Override
    @Transactional
    public StopId create(CreateStopCommand command) {
        for (LineId lineId : command.servedLines()) {
            if (!lineLookupPort.exists(lineId)) {
                throw new InvalidLineReferenceException(lineId);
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
