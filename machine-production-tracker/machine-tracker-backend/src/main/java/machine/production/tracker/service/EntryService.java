package machine.production.tracker.service;

import machine.production.tracker.dto.*;
import machine.production.tracker.exception.EntryNotFoundException;
import machine.production.tracker.model.Entry;
import machine.production.tracker.repository.EntryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class EntryService {
    private final EntryRepository repository;

    public EntryService(EntryRepository repository) {
        this.repository = repository;
    }

    public EntryResponse create(CreateEntryRequest r) {
        ValidationUtils.validateMachine(r.getMachineId());
        ValidationUtils.validateQuantities(r.getProducedQty(), r.getRejectedQty());
        Entry e = Entry.builder().entryId(UUID.randomUUID().toString()).machineId(r.getMachineId())
                .shiftDate(r.getShiftDate()).hour(r.getHour()).producedQty(r.getProducedQty())
                .rejectedQty(r.getRejectedQty()).build();
        return response(repository.save(e));
    }

    public List<EntryResponse> get(String machineId, LocalDate date) {
        ValidationUtils.validateMachine(machineId);
        return repository.findByMachineAndDate(machineId, date).stream().map(this::response).toList();
    }

    public EntryResponse update(String id, UpdateEntryRequest r) {
        ValidationUtils.validateQuantities(r.getProducedQty(), r.getRejectedQty());
        Entry e = repository.findByEntryId(id).orElseThrow(() -> new EntryNotFoundException("Entry not found: " + id));
        e.setProducedQty(r.getProducedQty());
        e.setRejectedQty(r.getRejectedQty());
        return response(repository.update(e));
    }

    public void delete(String id) {
        repository.delete(id);
    }

    private EntryResponse response(Entry e) {
        return EntryResponse.builder().entryId(e.getEntryId()).machineId(e.getMachineId()).shiftDate(e.getShiftDate())
                .hour(e.getHour()).producedQty(e.getProducedQty()).rejectedQty(e.getRejectedQty()).build();
    }
}
