package io.spring.training.boot.ticket_drop.event.application.view;

import io.spring.training.boot.ticket_drop.shared.domain.Money;

import java.util.UUID;

public record TierView(UUID id, String name, Money price, int capacity, int sold) {

}
