package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.stop.application.command.UpdateServedLinesCommand;
import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.port.in.UpdateServedLinesUseCase;
import ma.wimoov.stop.application.port.out.BusLookupPort;
import ma.wimoov.stop.domain.exception.InvalidBusLineReferenceException;
import ma.wimoov.stop.domain.exception.StopNotFoundException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;

@Component
public class UpdateServedLinesService implements UpdateServedLinesUseCase {

    private final StopRepository stopRepository;
    private final BusLookupPort busLookupPort;

    public UpdateServedLinesService(StopRepository stopRepository, BusLookupPort busLookupPort) {
        this.stopRepository = stopRepository;
        this.busLookupPort = busLookupPort;
    }

    @Override
    @Transactional
    public StopView updateServedLines(UpdateServedLinesCommand command) {
        Stop stop = stopRepository.findById(command.id()).orElseThrow(() -> new StopNotFoundException(command.id()));
        for (BusId busId : command.servedLines()) {
            if (!busLookupPort.exists(busId)) {
                throw new InvalidBusLineReferenceException(busId);
            }
        }
        Stop updated = stopRepository.save(stop.withServedLines(command.servedLines()));
        return StopView.from(updated);
    }
}
