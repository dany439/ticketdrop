package io.spring.training.boot.ticket_drop.order.domain;

import io.spring.training.boot.ticket_drop.shared.domain.BusinessRuleViolationException;

public class OrderRuleViolationException extends BusinessRuleViolationException {
    public OrderRuleViolationException(String message) {
        super(message);
    }
}
