package ma.wimoov.line.web.response;

import ma.wimoov.line.application.dto.LineView;

public record LineResponse(String id, String number, String type, String status, String description) {

    public static LineResponse from(LineView view) {
        return new LineResponse(view.id().toString(), view.number(), view.type().name(), view.status().name(),
                view.description());
    }
}
