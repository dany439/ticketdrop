package io.spring.training.boot.ticket_drop.event.application.command;

import io.spring.training.boot.ticket_drop.shared.domain.Money;

/** Input of AddTierUseCase. */
public record AddTierCommand(String name, Money price, int capacity) {
}
