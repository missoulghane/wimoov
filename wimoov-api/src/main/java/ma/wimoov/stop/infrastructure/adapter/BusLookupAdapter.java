package ma.wimoov.stop.infrastructure.adapter;

import org.springframework.stereotype.Component;

import ma.wimoov.bus.application.port.in.GetBusUseCase;
import ma.wimoov.bus.application.query.GetBusQuery;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.shared.exception.ResourceNotFoundException;
import ma.wimoov.stop.application.port.out.BusLookupPort;

/**
 * Cross-feature adapter: delegates to bus's public port-in (GetBusUseCase), never
 * to bus's repository directly (rule 5).
 */
@Component
public class BusLookupAdapter implements BusLookupPort {

    private final GetBusUseCase getBusUseCase;

    public BusLookupAdapter(GetBusUseCase getBusUseCase) {
        this.getBusUseCase = getBusUseCase;
    }

    @Override
    public boolean exists(BusId busId) {
        try {
            getBusUseCase.getBus(new GetBusQuery(busId));
            return true;
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}
