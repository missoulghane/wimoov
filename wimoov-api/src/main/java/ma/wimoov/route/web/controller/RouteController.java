package ma.wimoov.route.web.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.application.command.CreateRouteCommand;
import ma.wimoov.route.application.command.DeleteRouteCommand;
import ma.wimoov.route.application.command.UpdateRouteCommand;
import ma.wimoov.route.application.command.UpdateRouteStopsCommand;
import ma.wimoov.route.application.port.in.CreateRouteUseCase;
import ma.wimoov.route.application.port.in.DeleteRouteUseCase;
import ma.wimoov.route.application.port.in.GetRouteUseCase;
import ma.wimoov.route.application.port.in.ListRoutesUseCase;
import ma.wimoov.route.application.port.in.UpdateRouteStopsUseCase;
import ma.wimoov.route.application.port.in.UpdateRouteUseCase;
import ma.wimoov.route.application.query.GetRouteQuery;
import ma.wimoov.route.application.query.ListRoutesQuery;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.route.web.request.CreateRouteRequest;
import ma.wimoov.route.web.request.RouteStopItemRequest;
import ma.wimoov.route.web.request.UpdateRouteRequest;
import ma.wimoov.route.web.request.UpdateRouteStopsRequest;
import ma.wimoov.route.web.response.PagedRouteResponse;
import ma.wimoov.route.web.response.RouteResponse;
import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * Referential data, shared by every authenticated user for reads; mutations are
 * reserved to administrators. Single controller since the URLs are shared between
 * "read" and "write" access, with per-method @PreAuthorize (rule 6).
 */
@RestController
@RequestMapping("/routes")
public class RouteController {

    private final CreateRouteUseCase createRouteUseCase;
    private final UpdateRouteUseCase updateRouteUseCase;
    private final UpdateRouteStopsUseCase updateRouteStopsUseCase;
    private final DeleteRouteUseCase deleteRouteUseCase;
    private final GetRouteUseCase getRouteUseCase;
    private final ListRoutesUseCase listRoutesUseCase;

    public RouteController(CreateRouteUseCase createRouteUseCase, UpdateRouteUseCase updateRouteUseCase,
                            UpdateRouteStopsUseCase updateRouteStopsUseCase, DeleteRouteUseCase deleteRouteUseCase,
                            GetRouteUseCase getRouteUseCase, ListRoutesUseCase listRoutesUseCase) {
        this.createRouteUseCase = createRouteUseCase;
        this.updateRouteUseCase = updateRouteUseCase;
        this.updateRouteStopsUseCase = updateRouteStopsUseCase;
        this.deleteRouteUseCase = deleteRouteUseCase;
        this.getRouteUseCase = getRouteUseCase;
        this.listRoutesUseCase = listRoutesUseCase;
    }

    @GetMapping
    public PagedRouteResponse list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
                                    @RequestParam(required = false) String lineId) {
        LineId lineIdFilter = lineId != null ? LineId.of(lineId) : null;
        return PagedRouteResponse.from(
                listRoutesUseCase.listRoutes(new ListRoutesQuery(PageRequest.of(page, size), lineIdFilter)));
    }

    @GetMapping("/{id}")
    public RouteResponse getById(@PathVariable String id) {
        return RouteResponse.from(getRouteUseCase.getRoute(new GetRouteQuery(RouteId.of(id))));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CreateRouteRequest request) {
        CreateRouteCommand command = new CreateRouteCommand(
                LineId.of(request.lineId()), request.direction(), StopId.of(request.originStopId()),
                StopId.of(request.destinationStopId()), toRouteStops(request.stops()));
        RouteId id = createRouteUseCase.create(command);
        return ResponseEntity.created(URI.create("/api/v1/routes/" + id)).build();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public RouteResponse update(@PathVariable String id, @Valid @RequestBody UpdateRouteRequest request) {
        UpdateRouteCommand command = new UpdateRouteCommand(
                RouteId.of(id), LineId.of(request.lineId()), request.direction(), StopId.of(request.originStopId()),
                StopId.of(request.destinationStopId()));
        return RouteResponse.from(updateRouteUseCase.update(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}/stops")
    public RouteResponse updateStops(@PathVariable String id, @Valid @RequestBody UpdateRouteStopsRequest request) {
        UpdateRouteStopsCommand command = new UpdateRouteStopsCommand(RouteId.of(id), toRouteStops(request.stops()));
        return RouteResponse.from(updateRouteStopsUseCase.updateStops(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        deleteRouteUseCase.delete(new DeleteRouteCommand(RouteId.of(id)));
    }

    private static List<RouteStop> toRouteStops(List<RouteStopItemRequest> items) {
        return items.stream()
                .map(item -> new RouteStop(StopId.of(item.stopId()), item.timeFromPreviousSeconds(),
                        item.distanceFromPreviousMeters()))
                .toList();
    }
}
