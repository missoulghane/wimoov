package ma.wimoov.line.application.port.in;

import ma.wimoov.line.application.command.DeleteLineCommand;

public interface DeleteLineUseCase {

    void delete(DeleteLineCommand command);
}
