package ma.wimoov.stop.web.response;

import java.util.Set;
import java.util.stream.Collectors;

import ma.wimoov.stop.application.dto.StopView;

public record StopResponse(String id, String name, double latitude, double longitude, Set<String> servedLines,
                            Set<String> equipment) {

    public static StopResponse from(StopView view) {
        return new StopResponse(
                view.id().toString(),
                view.name(),
                view.latitude(),
                view.longitude(),
                view.servedLines().stream().map(Object::toString).collect(Collectors.toSet()),
                view.equipment().stream().map(Enum::name).collect(Collectors.toSet()));
    }
}
