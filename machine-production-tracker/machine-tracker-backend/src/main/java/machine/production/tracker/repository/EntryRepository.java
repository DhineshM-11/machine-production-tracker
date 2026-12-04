package machine.production.tracker.repository;

import machine.production.tracker.model.Entry;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EntryRepository {
    Entry save(Entry entry);

    List<Entry> findByMachineAndDate(String machineId, LocalDate date);

    Optional<Entry> findByEntryId(String entryId);

    Entry update(Entry entry);

    void delete(String entryId);
}
