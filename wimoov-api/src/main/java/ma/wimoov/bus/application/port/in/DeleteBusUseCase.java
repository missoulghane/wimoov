package ma.wimoov.bus.application.port.in;

import ma.wimoov.bus.application.command.DeleteBusCommand;

public interface DeleteBusUseCase {

    void delete(DeleteBusCommand command);
}
