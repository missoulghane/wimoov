package ma.wimoov.line.application.command;

import ma.wimoov.line.domain.valueobject.LineType;

public record CreateLineCommand(String number, LineType type, String description) {
}
