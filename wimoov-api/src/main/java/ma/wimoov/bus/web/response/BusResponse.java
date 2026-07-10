package ma.wimoov.bus.web.response;

import ma.wimoov.bus.application.dto.BusView;

public record BusResponse(String id, String number, String type, String status, String description) {

    public static BusResponse from(BusView view) {
        return new BusResponse(view.id().toString(), view.number(), view.type().name(), view.status().name(),
                view.description());
    }
}
