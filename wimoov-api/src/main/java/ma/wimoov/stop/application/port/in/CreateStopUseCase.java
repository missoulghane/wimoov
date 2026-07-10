package ma.wimoov.stop.application.port.in;

import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.domain.valueobject.StopId;

public interface CreateStopUseCase {

    StopId create(CreateStopCommand command);
}
