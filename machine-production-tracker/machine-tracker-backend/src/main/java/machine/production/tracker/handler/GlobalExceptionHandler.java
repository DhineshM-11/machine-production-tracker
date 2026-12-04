package machine.production.tracker.handler;

import machine.production.tracker.dto.ApiErrorResponse;
import machine.production.tracker.exception.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({ BusinessValidationException.class, InvalidMachineException.class })
    public ResponseEntity<ApiErrorResponse> badRequest(RuntimeException e) {
        return response(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DuplicateEntryException.class)
    public ResponseEntity<ApiErrorResponse> conflict(DuplicateEntryException e) {
        return response(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(EntryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> notFound(EntryNotFoundException e) {
        return response(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> invalid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream().findFirst().map(x -> x.getDefaultMessage())
                .orElse("Request validation failed");
        return response(HttpStatus.BAD_REQUEST, msg);
    }

    @ExceptionHandler({ ResourceNotFoundException.class })
    public ResponseEntity<ApiErrorResponse> dbMissing(Exception e) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "DynamoDB table or index is not configured");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> other(Exception e) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred");
    }

    private ResponseEntity<ApiErrorResponse> response(HttpStatus s, String m) {
        return ResponseEntity.status(s)
                .body(ApiErrorResponse.builder().timestamp(Instant.now()).status(s.value()).message(m).build());
    }
}
