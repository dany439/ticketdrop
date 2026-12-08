package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.domain.TicketTier;

import java.math.BigDecimal;
import java.util.UUID;

public record TierResponse(UUID id, String name, BigDecimal price, int capacity, int sold) {

    public static TierResponse from(TicketTier tier) {
        return new TierResponse(tier.getId(), tier.getName(), tier.getPrice(), tier.getCapacity(), tier.getSold() );
    }
}
