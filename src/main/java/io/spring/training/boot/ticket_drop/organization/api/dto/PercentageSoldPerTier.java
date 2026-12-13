package io.spring.training.boot.ticket_drop.organization.api.dto;

import java.math.BigDecimal;

public record PercentageSoldPerTier(String title, String tierName, int sold, int capacity, BigDecimal percentageSold) {
}
