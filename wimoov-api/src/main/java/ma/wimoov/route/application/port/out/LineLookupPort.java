package ma.wimoov.route.application.port.out;

import ma.wimoov.line.domain.valueobject.LineId;

/**
 * Outbound port used to validate that a line exists before a route references it.
 * Implemented in route.infrastructure.adapter by delegating to line's public
 * port-in (GetLineUseCase) - never to line's repository directly (rule 5).
 */
public interface LineLookupPort {

    boolean exists(LineId lineId);
}
