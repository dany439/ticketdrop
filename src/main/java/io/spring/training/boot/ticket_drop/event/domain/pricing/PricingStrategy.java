package io.spring.training.boot.ticket_drop.event.domain.pricing;

import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

public interface PricingStrategy {
    Money pricePerSeat(TicketTier tier, PricingContext context);
}
