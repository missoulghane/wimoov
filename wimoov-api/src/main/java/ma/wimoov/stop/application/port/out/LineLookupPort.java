package ma.wimoov.stop.application.port.out;

import ma.wimoov.line.domain.valueobject.LineId;

/**
 * Outbound port used to validate that a line exists before stop references it
 * as a served line. Implemented in stop.infrastructure.adapter by delegating to
 * line's public port-in (GetLineUseCase) - never to line's repository directly (rule 5).
 */
public interface LineLookupPort {

    boolean exists(LineId lineId);
}
