package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.command.ChangeBusStatusCommand;
import ma.wimoov.bus.application.dto.BusView;

public interface ChangeBusStatusUseCase {

    BusView changeStatus(ChangeBusStatusCommand command);
}
