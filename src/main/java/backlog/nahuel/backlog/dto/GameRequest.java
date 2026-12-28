package backlog.nahuel.backlog.dto;

import backlog.nahuel.backlog.entity.GameStatus;
import backlog.nahuel.backlog.entity.Platform;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record GameRequest (
    @NotBlank @Size(max = 255)
    String title,
    @NotNull
    Platform platform,
    GameStatus status,
    @DecimalMin("1.0") @DecimalMax("10.0")
    BigDecimal rating,
    @Size(max = 1000)
    String notes,
    LocalDate startDate,
    LocalDate endDate
){
}
