package io.spring.training.boot.ticket_drop.organization.application.view;

import java.math.BigDecimal;

public record PercentageSoldPerTier(String title, String tierName, int sold, int capacity, BigDecimal percentageSold) {
}
