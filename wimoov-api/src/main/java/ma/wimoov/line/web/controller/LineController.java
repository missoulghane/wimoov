package ma.wimoov.line.web.controller;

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
import ma.wimoov.line.application.command.ChangeLineStatusCommand;
import ma.wimoov.line.application.command.CreateLineCommand;
import ma.wimoov.line.application.command.DeleteLineCommand;
import ma.wimoov.line.application.command.UpdateLineCommand;
import ma.wimoov.line.application.port.in.ChangeLineStatusUseCase;
import ma.wimoov.line.application.port.in.CreateLineUseCase;
import ma.wimoov.line.application.port.in.DeleteLineUseCase;
import ma.wimoov.line.application.port.in.GetLineUseCase;
import ma.wimoov.line.application.port.in.ListLinesUseCase;
import ma.wimoov.line.application.port.in.UpdateLineUseCase;
import ma.wimoov.line.application.query.GetLineQuery;
import ma.wimoov.line.application.query.ListLinesQuery;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.web.request.ChangeLineStatusRequest;
import ma.wimoov.line.web.request.CreateLineRequest;
import ma.wimoov.line.web.request.UpdateLineRequest;
import ma.wimoov.line.web.response.LineResponse;
import ma.wimoov.line.web.response.PagedLineResponse;
import ma.wimoov.shared.domain.pagination.PageRequest;

/**
 * Referential data, shared by every authenticated user for reads; mutations are
 * reserved to administrators. Single controller since the URLs are shared between
 * "read" and "write" access, with per-method @PreAuthorize (rule 6).
 */
@RestController
@RequestMapping("/lines")
public class LineController {

    private final CreateLineUseCase createLineUseCase;
    private final UpdateLineUseCase updateLineUseCase;
    private final ChangeLineStatusUseCase changeLineStatusUseCase;
    private final DeleteLineUseCase deleteLineUseCase;
    private final GetLineUseCase getLineUseCase;
    private final ListLinesUseCase listLinesUseCase;

    public LineController(CreateLineUseCase createLineUseCase, UpdateLineUseCase updateLineUseCase,
                           ChangeLineStatusUseCase changeLineStatusUseCase, DeleteLineUseCase deleteLineUseCase,
                           GetLineUseCase getLineUseCase, ListLinesUseCase listLinesUseCase) {
        this.createLineUseCase = createLineUseCase;
        this.updateLineUseCase = updateLineUseCase;
        this.changeLineStatusUseCase = changeLineStatusUseCase;
        this.deleteLineUseCase = deleteLineUseCase;
        this.getLineUseCase = getLineUseCase;
        this.listLinesUseCase = listLinesUseCase;
    }

    @GetMapping
    public PagedLineResponse list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PagedLineResponse.from(listLinesUseCase.listLines(new ListLinesQuery(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public LineResponse getById(@PathVariable String id) {
        return LineResponse.from(getLineUseCase.getLine(new GetLineQuery(LineId.of(id))));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CreateLineRequest request) {
        LineId id = createLineUseCase.create(new CreateLineCommand(request.number(), request.type(), request.description()));
        return ResponseEntity.created(URI.create("/api/v1/lines/" + id)).build();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public LineResponse update(@PathVariable String id, @Valid @RequestBody UpdateLineRequest request) {
        UpdateLineCommand command = new UpdateLineCommand(LineId.of(id), request.number(), request.type(), request.description());
        return LineResponse.from(updateLineUseCase.update(command));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PatchMapping("/{id}/status")
    public LineResponse changeStatus(@PathVariable String id, @Valid @RequestBody ChangeLineStatusRequest request) {
        return LineResponse.from(changeLineStatusUseCase.changeStatus(new ChangeLineStatusCommand(LineId.of(id), request.status())));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        deleteLineUseCase.delete(new DeleteLineCommand(LineId.of(id)));
    }
}
