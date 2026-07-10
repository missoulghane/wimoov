package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.stop.application.command.UpdateStopCommand;
import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.port.in.UpdateStopUseCase;
import ma.wimoov.stop.domain.exception.StopNotFoundException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.Location;

@Component
public class UpdateStopService implements UpdateStopUseCase {

    private final StopRepository stopRepository;

    public UpdateStopService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    @Override
    @Transactional
    public StopView update(UpdateStopCommand command) {
        Stop stop = stopRepository.findById(command.id()).orElseThrow(() -> new StopNotFoundException(command.id()));
        Stop updated = stopRepository.save(stop.withDetails(
                command.name(), new Location(command.latitude(), command.longitude()), command.equipment()));
        return StopView.from(updated);
    }
}
