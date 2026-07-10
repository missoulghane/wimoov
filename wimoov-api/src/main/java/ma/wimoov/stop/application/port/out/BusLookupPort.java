package ma.wimoov.stop.application.port.out;

import ma.wimoov.bus.domain.valueobject.BusId;

/**
 * Outbound port used to validate that a bus line exists before stop references it
 * as a served line. Implemented in stop.infrastructure.adapter by delegating to
 * bus's public port-in (GetBusUseCase) - never to bus's repository directly (rule 5).
 */
public interface BusLookupPort {

    boolean exists(BusId busId);
}
