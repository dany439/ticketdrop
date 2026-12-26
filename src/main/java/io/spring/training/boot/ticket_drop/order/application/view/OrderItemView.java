package io.spring.training.boot.ticket_drop.order.application.view;

import io.spring.training.boot.ticket_drop.shared.domain.Money;

import java.util.UUID;

public record OrderItemView(UUID tierId, int quantity, Money pricePerSeat) {
}
