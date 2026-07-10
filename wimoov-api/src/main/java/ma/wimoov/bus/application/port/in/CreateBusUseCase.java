package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.command.CreateBusCommand;
import ma.wimoov.bus.domain.valueobject.BusId;

public interface CreateBusUseCase {

    BusId create(CreateBusCommand command);
}
