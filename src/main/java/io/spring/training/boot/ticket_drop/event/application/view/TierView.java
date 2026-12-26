package io.spring.training.boot.ticket_drop.event.application.view;

import io.spring.training.boot.ticket_drop.event.domain.PricingType;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Promo codes are left out on purpose: anyone can read an event, so they would leak. */
public record TierView(UUID id, String name, Money price, int capacity, int sold,
                       PricingType pricingType, Money earlyBirdPrice, OffsetDateTime earlyBirdUntil) {

}
