package io.spring.training.boot.ticket_drop.organization.application.view;

import java.math.BigDecimal;

public record EventRevenue(String title, BigDecimal revenue) {
}
