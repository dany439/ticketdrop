package io.spring.training.boot.ticket_drop.order.api.dto;

import jakarta.validation.constraints.Size;

/** The whole body is optional: only promo code tiers use it. */
public record ConfirmHoldRequest(@Size(max=50) String promoCode) {
}
