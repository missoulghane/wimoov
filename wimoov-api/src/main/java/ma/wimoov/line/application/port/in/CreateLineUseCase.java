package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.command.CreateLineCommand;
import ma.wimoov.line.domain.valueobject.LineId;

public interface CreateLineUseCase {

    LineId create(CreateLineCommand command);
}
