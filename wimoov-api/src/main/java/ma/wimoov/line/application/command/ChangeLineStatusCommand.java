package ma.wimoov.line.application.command;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;

public record ChangeLineStatusCommand(LineId id, LineStatus status) {
}
