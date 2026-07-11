package ma.wimoov.line.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.port.in.ListLinesUseCase;
import ma.wimoov.line.application.query.ListLinesQuery;
import ma.wimoov.line.domain.repository.LineRepository;
import ma.wimoov.shared.domain.pagination.Page;

@Component
public class ListLinesService implements ListLinesUseCase {

    private final LineRepository lineRepository;

    public ListLinesService(LineRepository lineRepository) {
        this.lineRepository = lineRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LineView> listLines(ListLinesQuery query) {
        return lineRepository.findAll(query.pageRequest()).map(LineView::from);
    }
}
