package io.spring.training.boot.ticket_drop.order.application.command;

import java.util.UUID;

public record PlaceOrderCommand(UUID holdId, String promoCode) {
}
