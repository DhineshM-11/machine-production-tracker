package machine.production.tracker.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateEntryRequest {
    @NotNull
    @Min(0)
    private Integer producedQty;
    @NotNull
    @Min(0)
    private Integer rejectedQty;
}
