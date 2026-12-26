package io.spring.training.boot.ticket_drop.event.domain.pricing;

import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

public class RegularPricing implements PricingStrategy {

    @Override
    public Money pricePerSeat(TicketTier tier, PricingContext context) {
        return tier.getPrice();
    }
}
