package ma.wimoov.stop.application.port.in;

import ma.wimoov.stop.application.command.DeleteStopCommand;

public interface DeleteStopUseCase {

    void delete(DeleteStopCommand command);
}
