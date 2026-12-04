package machine.production.tracker.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
@Data
public class CreateEntryRequest {
 @NotBlank private String machineId;
 @NotNull private LocalDate shiftDate;
 @NotNull @Min(0) @Max(23) private Integer hour;
 @NotNull @Min(0) private Integer producedQty;
 @NotNull @Min(0) private Integer rejectedQty;
}
