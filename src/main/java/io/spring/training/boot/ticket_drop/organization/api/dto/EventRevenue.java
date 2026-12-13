package io.spring.training.boot.ticket_drop.organization.api.dto;

import java.math.BigDecimal;

public record EventRevenue(String title, BigDecimal revenue) {
}
