package ma.wimoov.stop.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.stop.application.dto.StopView;
import ma.wimoov.stop.application.port.in.GetStopUseCase;
import ma.wimoov.stop.application.query.GetStopQuery;
import ma.wimoov.stop.domain.exception.StopNotFoundException;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;

@Component
public class GetStopService implements GetStopUseCase {

    private final StopRepository stopRepository;

    public GetStopService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public StopView getStop(GetStopQuery query) {
        Stop stop = stopRepository.findById(query.id()).orElseThrow(() -> new StopNotFoundException(query.id()));
        return StopView.from(stop);
    }
}
