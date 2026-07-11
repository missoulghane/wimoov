package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.query.ListLinesQuery;
import ma.wimoov.shared.domain.pagination.Page;

public interface ListLinesUseCase {

    Page<LineView> listLines(ListLinesQuery query);
}
