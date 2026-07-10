package ma.wimoov.bus.web.controller;

import java.net.URI;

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
import ma.wimoov.bus.application.command.ChangeBusStatusCommand;
import ma.wimoov.bus.application.command.CreateBusCommand;
import ma.wimoov.bus.application.command.DeleteBusCommand;
import ma.wimoov.bus.application.command.UpdateBusCommand;
import ma.wimoov.bus.application.port.in.ChangeBusStatusUseCase;
import ma.wimoov.bus.application.port.in.CreateBusUseCase;
import ma.wimoov.bus.application.port.in.DeleteBusUseCase;
import ma.wimoov.bus.application.port.in.GetBusUseCase;
import ma.wimoov.bus.application.port.in.ListBusesUseCase;
import ma.wimoov.bus.application.port.in.UpdateBusUseCase;
import ma.wimoov.bus.application.query.GetBusQuery;
import ma.wimoov.bus.application.query.ListBusesQuery;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.web.request.ChangeBusStatusRequest;
import ma.wimoov.bus.web.request.CreateBusRequest;
import ma.wimoov.bus.web.request.UpdateBusRequest;
import ma.wimoov.bus.web.response.BusResponse;
import ma.wimoov.bus.web.response.PagedBusResponse;
import ma.wimoov.shared.domain.pagination.PageRequest;

/**
 * Referential data, shared by every authenticated user for reads; mutations are
 * reserved to administrators. Single controller since the URLs are shared between
 * "read" and "write" access, with per-method @PreAuthorize (rule 6).
 */
@RestController
@RequestMapping("/buses")
public class BusController {

    private final CreateBusUseCase createBusUseCase;
    private final UpdateBusUseCase updateBusUseCase;
    private final ChangeBusStatusUseCase changeBusStatusUseCase;
    private final DeleteBusUseCase deleteBusUseCase;
    private final GetBusUseCase getBusUseCase;
    private final ListBusesUseCase listBusesUseCase;

    public BusController(CreateBusUseCase createBusUseCase, UpdateBusUseCase updateBusUseCase,
                          ChangeBusStatusUseCase changeBusStatusUseCase, DeleteBusUseCase deleteBusUseCase,
                          GetBusUseCase getBusUseCase, ListBusesUseCase listBusesUseCase) {
        this.createBusUseCase = createBusUseCase;
        this.updateBusUseCase = updateBusUseCase;
        this.changeBusStatusUseCase = changeBusStatusUseCase;
        this.deleteBusUseCase = deleteBusUseCase;
        this.getBusUseCase = getBusUseCase;
        this.listBusesUseCase = listBusesUseCase;
    }

    @GetMapping
    public PagedBusResponse list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PagedBusResponse.from(listBusesUseCase.listBuses(new ListBusesQuery(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public BusResponse getById(@PathVariable String id) {
        return BusResponse.from(getBusUseCase.getBus(new GetBusQuery(BusId.of(id))));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CreateBusRequest request) {
        BusId id = createBusUseCase.create(new CreateBusCommand(request.number(), request.type(), request.description()));
        return ResponseEntity.created(URI.create("/api/v1/buses/" + id)).build();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public BusResponse update(@PathVariable String id, @Valid @RequestBody UpdateBusRequest request) {
        UpdateBusCommand command = new UpdateBusCommand(BusId.of(id), request.number(), request.type(), request.description());
        return BusResponse.from(updateBusUseCase.update(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}/status")
    public BusResponse changeStatus(@PathVariable String id, @Valid @RequestBody ChangeBusStatusRequest request) {
        return BusResponse.from(changeBusStatusUseCase.changeStatus(new ChangeBusStatusCommand(BusId.of(id), request.status())));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        deleteBusUseCase.delete(new DeleteBusCommand(BusId.of(id)));
    }
}
