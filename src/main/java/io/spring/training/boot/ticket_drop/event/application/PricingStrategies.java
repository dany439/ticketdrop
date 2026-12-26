package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.event.domain.pricing.PricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PricingStrategies {

    Map<String, PricingStrategy> map;

    public PricingStrategies(Map<String, PricingStrategy> map) {
        this.map = map;
    }

    public PricingStrategy forTier(TicketTier tier){
        var result = map.get(tier.getPricingType().name());
        if (result == null)
            throw new IllegalStateException("Tier pricing type " + tier.getPricingType().name() + " not allowed");
        return result;
    }
}
