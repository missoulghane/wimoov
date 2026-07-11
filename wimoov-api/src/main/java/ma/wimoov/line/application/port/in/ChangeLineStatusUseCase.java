package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.command.ChangeLineStatusCommand;
import ma.wimoov.line.application.dto.LineView;

public interface ChangeLineStatusUseCase {

    LineView changeStatus(ChangeLineStatusCommand command);
}
