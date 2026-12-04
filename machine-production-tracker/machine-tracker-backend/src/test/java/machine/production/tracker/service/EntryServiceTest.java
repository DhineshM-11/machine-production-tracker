package machine.production.tracker.service;

import machine.production.tracker.dto.*;
import machine.production.tracker.exception.*;
import machine.production.tracker.model.Entry;
import machine.production.tracker.repository.EntryRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntryServiceTest {
    @Mock
    EntryRepository repository;
    @InjectMocks
    EntryService service;

    private CreateEntryRequest request(String machine, int p, int r) {
        CreateEntryRequest x = new CreateEntryRequest();
        x.setMachineId(machine);
        x.setShiftDate(LocalDate.of(2026, 12, 1));
        x.setHour(10);
        x.setProducedQty(p);
        x.setRejectedQty(r);
        return x;
    }

    @Test
    void invalidMachineId() {
        assertThrows(InvalidMachineException.class, () -> service.create(request("IMM-99", 20, 1)));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectedQtyGreaterThanProducedQty() {
        assertEquals("Rejected quantity cannot exceed produced quantity",
                assertThrows(BusinessValidationException.class, () -> service.create(request("IMM-01", 5, 6)))
                        .getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void duplicateEntry() {
        when(repository.save(any())).thenThrow(new DuplicateEntryException("duplicate"));
        assertThrows(DuplicateEntryException.class, () -> service.create(request("IMM-01", 10, 1)));
    }

    @Test
    void updateEntry() {
        Entry e = Entry.builder().entryId("id-1").machineId("IMM-01").shiftDate(LocalDate.of(2026, 12, 1)).hour(10)
                .producedQty(10).rejectedQty(1).build();
        when(repository.findByEntryId("id-1")).thenReturn(Optional.of(e));
        when(repository.update(any())).thenAnswer(a -> a.getArgument(0));
        UpdateEntryRequest u = new UpdateEntryRequest();
        u.setProducedQty(25);
        u.setRejectedQty(2);
        EntryResponse result = service.update("id-1", u);
        assertEquals(25, result.getProducedQty());
        verify(repository).update(e);
    }

    @Test
    void deleteEntry() {
        service.delete("id-1");
        verify(repository).delete("id-1");
    }
}
