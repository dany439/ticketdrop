package io.spring.training.boot.ticket_drop.event.domain.pricing;

import io.spring.training.boot.ticket_drop.event.domain.DiscountType;
import io.spring.training.boot.ticket_drop.event.domain.EventRuleViolationException;
import io.spring.training.boot.ticket_drop.event.domain.PricingType;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

public class PromoCodePricing implements PricingStrategy {
    @Override
    public Money pricePerSeat(TicketTier tier, PricingContext context) {
        if (context.promoCode() == null || context.promoCode().isBlank())
            return tier.getPrice();

        var result = tier.promoCode(context.promoCode().toUpperCase())
                .orElseThrow(() -> new EventRuleViolationException("Promo code not found: " + context.promoCode()));

        if (tier.getPricingType() == PricingType.PROMO_CODE) {
            if (result.type() == DiscountType.FIXED)
                return tier.getPrice().minus(new Money(result.value(), tier.getPrice().currency()));
            else
                return tier.getPrice().percentOff(result.value());
        } else return tier.getPrice();
    }
}
