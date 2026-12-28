package com.nahuel.backlog.dto;

import com.nahuel.backlog.entity.GameStatus;
import com.nahuel.backlog.entity.Platform;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record GameResponse(
        Long gameId,
        String title,
        Platform platform,
        GameStatus status,
        BigDecimal rating,
        String notes,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
