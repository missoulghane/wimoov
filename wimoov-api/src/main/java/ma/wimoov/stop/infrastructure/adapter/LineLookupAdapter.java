package ma.wimoov.stop.infrastructure.adapter;

import org.springframework.stereotype.Component;

import ma.wimoov.line.application.port.in.GetLineUseCase;
import ma.wimoov.line.application.query.GetLineQuery;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.exception.ResourceNotFoundException;
import ma.wimoov.stop.application.port.out.LineLookupPort;

/**
 * Cross-feature adapter: delegates to line's public port-in (GetLineUseCase), never
 * to line's repository directly (rule 5). Named explicitly since route also has its
 * own LineLookupAdapter (each feature owns its own port - rule 6) and Spring's
 * default component name is the unqualified class name.
 */
@Component("stopLineLookupAdapter")
public class LineLookupAdapter implements LineLookupPort {

    private final GetLineUseCase getLineUseCase;

    public LineLookupAdapter(GetLineUseCase getLineUseCase) {
        this.getLineUseCase = getLineUseCase;
    }

    @Override
    public boolean exists(LineId lineId) {
        try {
            getLineUseCase.getLine(new GetLineQuery(lineId));
            return true;
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}
