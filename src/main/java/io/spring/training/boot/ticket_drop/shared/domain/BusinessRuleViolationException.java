package io.spring.training.boot.ticket_drop.shared.domain;

/**
 * Base for "the request is valid but a domain rule forbids it". Mapped to 409 by GlobalExceptionHandler.
 */
public abstract class BusinessRuleViolationException extends RuntimeException {
    protected BusinessRuleViolationException(String message) {
        super(message);
    }
}
