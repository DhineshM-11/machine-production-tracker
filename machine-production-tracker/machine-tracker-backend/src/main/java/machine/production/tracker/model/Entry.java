package machine.production.tracker.model;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Entry {
    private String entryId;
    private String machineId;
    private LocalDate shiftDate;
    private Integer hour;
    private Integer producedQty;
    private Integer rejectedQty;

    public String getDateHour() {
        return shiftDate + "#" + String.format("%02d", hour);
    }
}
