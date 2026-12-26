package io.spring.training.boot.ticket_drop.order.application.view;

import io.spring.training.boot.ticket_drop.order.domain.OrderStatus;
import io.spring.training.boot.ticket_drop.shared.domain.Money;

import java.util.List;
import java.util.UUID;

public record OrderView(UUID id, UUID eventId, List<OrderItemView> items, Money total, OrderStatus status) {
}
