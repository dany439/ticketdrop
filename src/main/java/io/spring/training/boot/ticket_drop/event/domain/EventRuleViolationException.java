package io.spring.training.boot.ticket_drop.event.domain;

public class EventRuleViolationException extends RuntimeException {
    public EventRuleViolationException(String message) {
        super(message);
    }
}
