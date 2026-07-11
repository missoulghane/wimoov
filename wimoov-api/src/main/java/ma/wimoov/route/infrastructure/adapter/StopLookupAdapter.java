package ma.wimoov.route.infrastructure.adapter;

import org.springframework.stereotype.Component;

import ma.wimoov.route.application.port.out.StopLookupPort;
import ma.wimoov.shared.exception.ResourceNotFoundException;
import ma.wimoov.stop.application.port.in.GetStopUseCase;
import ma.wimoov.stop.application.query.GetStopQuery;
import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * Cross-feature adapter: delegates to stop's public port-in (GetStopUseCase), never
 * to stop's repository directly (rule 5).
 */
@Component
public class StopLookupAdapter implements StopLookupPort {

    private final GetStopUseCase getStopUseCase;

    public StopLookupAdapter(GetStopUseCase getStopUseCase) {
        this.getStopUseCase = getStopUseCase;
    }

    @Override
    public boolean exists(StopId stopId) {
        try {
            getStopUseCase.getStop(new GetStopQuery(stopId));
            return true;
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}
