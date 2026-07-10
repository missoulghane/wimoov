package ma.wimoov.bus.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.bus.application.dto.BusView;
import ma.wimoov.bus.application.port.in.GetBusUseCase;
import ma.wimoov.bus.application.query.GetBusQuery;
import ma.wimoov.bus.domain.exception.BusNotFoundException;
import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.repository.BusRepository;

@Component
public class GetBusService implements GetBusUseCase {

    private final BusRepository busRepository;

    public GetBusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BusView getBus(GetBusQuery query) {
        Bus bus = busRepository.findById(query.id()).orElseThrow(() -> new BusNotFoundException(query.id()));
        return BusView.from(bus);
    }
}
