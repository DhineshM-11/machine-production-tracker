package machine.production.tracker.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryResponse {
    private String entryId;
    private String machineId;
    private LocalDate shiftDate;
    private Integer hour;
    private Integer producedQty;
    private Integer rejectedQty;
}
