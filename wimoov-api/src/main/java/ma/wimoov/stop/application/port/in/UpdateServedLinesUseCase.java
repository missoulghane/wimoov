package ma.wimoov.stop.application.port.in;

import ma.wimoov.stop.application.command.UpdateServedLinesCommand;
import ma.wimoov.stop.application.dto.StopView;

public interface UpdateServedLinesUseCase {

    StopView updateServedLines(UpdateServedLinesCommand command);
}
