package io.spring.training.boot.ticket_drop.event.domain.pricing;

import java.time.OffsetDateTime;

public record PricingContext(int quantity, OffsetDateTime now, String promoCode) {}
