package io.spring.training.boot.ticket_drop.event.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TierResponse(UUID id, String name, BigDecimal price, int capacity, int sold) {

}
