package io.spring.training.boot.ticket_drop.event.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateTierRequest(
        @NotBlank @Size(max=100) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer=6, fraction=2) BigDecimal price,
        @Positive int capacity) {
}
