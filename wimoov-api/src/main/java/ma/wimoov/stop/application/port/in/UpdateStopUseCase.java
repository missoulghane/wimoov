package ma.wimoov.stop.application.port.in;

import ma.wimoov.stop.application.command.UpdateStopCommand;
import ma.wimoov.stop.application.dto.StopView;

public interface UpdateStopUseCase {

    StopView update(UpdateStopCommand command);
}
