package io.spring.training.boot.ticket_drop.event.application.command;

import java.math.BigDecimal;

/** Input of AddTierUseCase. */
public record AddTierCommand(String name, BigDecimal price, int capacity) {
}
