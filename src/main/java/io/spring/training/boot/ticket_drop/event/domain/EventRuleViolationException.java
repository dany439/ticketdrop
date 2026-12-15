package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.shared.domain.BusinessRuleViolationException;

public class EventRuleViolationException extends BusinessRuleViolationException {
    public EventRuleViolationException(String message) {
        super(message);
    }
}
