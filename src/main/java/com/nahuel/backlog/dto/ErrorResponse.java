package com.nahuel.backlog.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        String message,
        int code,
        LocalDateTime timestamp,
        List<String> errors
) {
}
