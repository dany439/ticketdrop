package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.application.command.AddTierCommand;
import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Currency;

public record CreateTierRequest(
        @NotBlank @Size(max=100) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer=6, fraction=2) BigDecimal price,
        @NotNull Currency currency,
        @Positive int capacity) {

    public AddTierCommand toCommand() {
        return new AddTierCommand(name, new Money(price, currency), capacity);
    }
}
