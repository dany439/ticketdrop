package io.spring.training.boot.ticket_drop.event.application.view;

import java.math.BigDecimal;
import java.util.UUID;

public record TierView(UUID id, String name, BigDecimal price, int capacity, int sold) {

}
