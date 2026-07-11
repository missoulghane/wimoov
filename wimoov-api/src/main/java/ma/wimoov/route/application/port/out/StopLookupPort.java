package ma.wimoov.route.application.port.out;

import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * Outbound port used to validate that a stop exists before a route references it
 * (as origin, destination, or an item in its ordered itinerary). Implemented in
 * route.infrastructure.adapter by delegating to stop's public port-in
 * (GetStopUseCase) - never to stop's repository directly (rule 5).
 */
public interface StopLookupPort {

    boolean exists(StopId stopId);
}
