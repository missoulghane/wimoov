package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.application.command.UpdateServedLinesCommand;
import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.port.in.UpdateServedLinesUseCase;
import ma.wimoov.stop.application.port.out.LineLookupPort;
import ma.wimoov.stop.domain.exception.InvalidLineReferenceException;
import ma.wimoov.stop.domain.exception.StopNotFoundException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;

@Component
public class UpdateServedLinesService implements UpdateServedLinesUseCase {

    private final StopRepository stopRepository;
    private final LineLookupPort lineLookupPort;

    public UpdateServedLinesService(StopRepository stopRepository, LineLookupPort lineLookupPort) {
        this.stopRepository = stopRepository;
        this.lineLookupPort = lineLookupPort;
    }

    @Override
    @Transactional
    public StopView updateServedLines(UpdateServedLinesCommand command) {
        Stop stop = stopRepository.findById(command.id()).orElseThrow(() -> new StopNotFoundException(command.id()));
        for (LineId lineId : command.servedLines()) {
            if (!lineLookupPort.exists(lineId)) {
                throw new InvalidLineReferenceException(lineId);
            }
        }
        Stop updated = stopRepository.save(stop.withServedLines(command.servedLines()));
        return StopView.from(updated);
    }
}
