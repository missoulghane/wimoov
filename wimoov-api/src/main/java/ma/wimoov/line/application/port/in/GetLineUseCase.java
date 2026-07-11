package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.dto.LineView;
import ma.wimoov.line.application.query.GetLineQuery;

public interface GetLineUseCase {

    LineView getLine(GetLineQuery query);
}
