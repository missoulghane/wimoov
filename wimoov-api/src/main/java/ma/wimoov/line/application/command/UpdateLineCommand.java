package ma.wimoov.line.application.command;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineType;

public record UpdateLineCommand(LineId id, String number, LineType type, String description) {
}
