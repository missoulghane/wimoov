package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.port.in.GetLineUseCase;
import ma.wimoov.line.application.query.GetLineQuery;
import ma.wimoov.line.domain.exception.LineNotFoundException;
import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.repository.LineRepository;

@Component
public class GetLineService implements GetLineUseCase {

    private final LineRepository lineRepository;

    public GetLineService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public LineView getLine(GetLineQuery query) {
        Line line = lineRepository.findById(query.id()).orElseThrow(() -> new LineNotFoundException(query.id()));
        return LineView.from(line);
    }
}
