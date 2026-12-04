package machine.production.tracker.controller;

import jakarta.validation.Valid;
import machine.production.tracker.dto.*;
import machine.production.tracker.service.EntryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/entries")
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class EntryController {
    private final EntryService service;

    public EntryController(EntryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntryResponse create(@Valid @RequestBody CreateEntryRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<EntryResponse> get(
            @RequestParam String machineId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.get(machineId, date);
    }

    @PutMapping("/{entryId}")
    public EntryResponse update(
            @PathVariable String entryId,
            @Valid @RequestBody UpdateEntryRequest request) {
        return service.update(entryId, request);
    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String entryId) {
        service.delete(entryId);
    }
}
