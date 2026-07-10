package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.command.UpdateBusCommand;
import ma.wimoov.bus.application.dto.BusView;

public interface UpdateBusUseCase {

    BusView update(UpdateBusCommand command);
}
