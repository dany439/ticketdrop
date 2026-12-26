package io.spring.training.boot.ticket_drop.event.domain.pricing;

import io.spring.training.boot.ticket_drop.event.domain.PricingType;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

public class EarlyBirdPricing implements PricingStrategy {


    @Override
    public Money pricePerSeat(TicketTier tier, PricingContext context) {
        if (tier.getPricingType().equals(PricingType.EARLY_BIRD)
            && context.now().isBefore(tier.getEarlyBirdUntil()))
            return tier.getEarlyBirdPrice();

        //else
        return tier.getPrice();
    }
}
