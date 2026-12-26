package io.spring.training.boot.ticket_drop.event.application.command;

import io.spring.training.boot.ticket_drop.event.domain.PromoCode;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

import java.time.OffsetDateTime;
import java.util.List;

/** Input of AddTierUseCase. earlyBird is null and promoCodes is empty for a regular tier. */
public record AddTierCommand(String name, Money price, int capacity, EarlyBird earlyBird, List<PromoCode> promoCodes) {

    public record EarlyBird(Money price, OffsetDateTime until) {
    }
}
