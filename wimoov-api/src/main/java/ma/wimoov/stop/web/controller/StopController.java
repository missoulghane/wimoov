package ma.wimoov.stop.web.controller;

import java.net.URI;
import java.util.Set;
import java.util.stream.Collectors;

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
import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.stop.application.command.CreateStopCommand;
import ma.wimoov.stop.application.command.DeleteStopCommand;
import ma.wimoov.stop.application.command.UpdateServedLinesCommand;
import ma.wimoov.stop.application.command.UpdateStopCommand;
import ma.wimoov.stop.application.port.in.CreateStopUseCase;
import ma.wimoov.stop.application.port.in.DeleteStopUseCase;
import ma.wimoov.stop.application.port.in.GetStopUseCase;
import ma.wimoov.stop.application.port.in.ListStopsUseCase;
import ma.wimoov.stop.application.port.in.UpdateServedLinesUseCase;
import ma.wimoov.stop.application.port.in.UpdateStopUseCase;
import ma.wimoov.stop.application.query.GetStopQuery;
import ma.wimoov.stop.application.query.ListStopsQuery;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.stop.web.request.CreateStopRequest;
import ma.wimoov.stop.web.request.UpdateServedLinesRequest;
import ma.wimoov.stop.web.request.UpdateStopRequest;
import ma.wimoov.stop.web.response.PagedStopResponse;
import ma.wimoov.stop.web.response.StopResponse;

/**
 * Referential data, shared by every authenticated user for reads; mutations are
 * reserved to administrators. Single controller since the URLs are shared between
 * "read" and "write" access, with per-method @PreAuthorize (rule 6).
 */
@RestController
@RequestMapping("/stops")
public class StopController {

    private final CreateStopUseCase createStopUseCase;
    private final UpdateStopUseCase updateStopUseCase;
    private final UpdateServedLinesUseCase updateServedLinesUseCase;
    private final DeleteStopUseCase deleteStopUseCase;
    private final GetStopUseCase getStopUseCase;
    private final ListStopsUseCase listStopsUseCase;

    public StopController(CreateStopUseCase createStopUseCase, UpdateStopUseCase updateStopUseCase,
                           UpdateServedLinesUseCase updateServedLinesUseCase, DeleteStopUseCase deleteStopUseCase,
                           GetStopUseCase getStopUseCase, ListStopsUseCase listStopsUseCase) {
        this.createStopUseCase = createStopUseCase;
        this.updateStopUseCase = updateStopUseCase;
        this.updateServedLinesUseCase = updateServedLinesUseCase;
        this.deleteStopUseCase = deleteStopUseCase;
        this.getStopUseCase = getStopUseCase;
        this.listStopsUseCase = listStopsUseCase;
    }

    @GetMapping
    public PagedStopResponse list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PagedStopResponse.from(listStopsUseCase.listStops(new ListStopsQuery(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public StopResponse getById(@PathVariable String id) {
        return StopResponse.from(getStopUseCase.getStop(new GetStopQuery(StopId.of(id))));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CreateStopRequest request) {
        CreateStopCommand command = new CreateStopCommand(
                request.name(), request.latitude(), request.longitude(), toLineIds(request.servedLines()), request.equipment());
        StopId id = createStopUseCase.create(command);
        return ResponseEntity.created(URI.create("/api/v1/stops/" + id)).build();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public StopResponse update(@PathVariable String id, @Valid @RequestBody UpdateStopRequest request) {
        UpdateStopCommand command = new UpdateStopCommand(
                StopId.of(id), request.name(), request.latitude(), request.longitude(), request.equipment());
        return StopResponse.from(updateStopUseCase.update(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}/served-lines")
    public StopResponse updateServedLines(@PathVariable String id, @Valid @RequestBody UpdateServedLinesRequest request) {
        UpdateServedLinesCommand command = new UpdateServedLinesCommand(StopId.of(id), toLineIds(request.servedLines()));
        return StopResponse.from(updateServedLinesUseCase.updateServedLines(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        deleteStopUseCase.delete(new DeleteStopCommand(StopId.of(id)));
    }

    private static Set<LineId> toLineIds(Set<String> ids) {
        if (ids == null) {
            return Set.of();
        }
        return ids.stream().map(LineId::of).collect(Collectors.toSet());
    }
}
