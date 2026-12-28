package backlog.nahuel.backlog.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        String message,
        int code,
        LocalDateTime timestamp,
        List<String> errors
) {
}
