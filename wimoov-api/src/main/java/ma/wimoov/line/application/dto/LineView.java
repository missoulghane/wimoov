package ma.wimoov.line.application.dto;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;

public record LineView(LineId id, String number, LineType type, LineStatus status, String description) {

    public static LineView from(Line line) {
        return new LineView(line.getId(), line.getNumber(), line.getType(), line.getStatus(), line.getDescription());
    }
}
