package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.command.UpdateLineCommand;
import ma.wimoov.line.application.dto.LineView;

public interface UpdateLineUseCase {

    LineView update(UpdateLineCommand command);
}
