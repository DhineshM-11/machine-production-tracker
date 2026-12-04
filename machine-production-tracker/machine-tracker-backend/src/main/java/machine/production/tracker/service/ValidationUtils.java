package machine.production.tracker.service;

import machine.production.tracker.exception.*;
import java.util.Set;

public final class ValidationUtils {
    private static final Set<String> MACHINES = Set.of("IMM-01", "IMM-02", "IMM-03");

    private ValidationUtils() {
    }

    public static void validateMachine(String machineId) {
        if (machineId == null || !MACHINES.contains(machineId))
            throw new InvalidMachineException("Machine ID must be one of IMM-01, IMM-02, IMM-03");
    }

    public static void validateQuantities(int produced, int rejected) {
        if (rejected > produced)
            throw new BusinessValidationException("Rejected quantity cannot exceed produced quantity");
    }
}
