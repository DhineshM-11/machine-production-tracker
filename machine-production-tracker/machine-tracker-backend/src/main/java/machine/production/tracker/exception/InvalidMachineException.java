package machine.production.tracker.exception;

public class InvalidMachineException extends RuntimeException {
    public InvalidMachineException(String message) {
        super(message);
    }
}
