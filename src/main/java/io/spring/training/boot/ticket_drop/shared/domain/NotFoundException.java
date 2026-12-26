package io.spring.training.boot.ticket_drop.shared.domain;

/**
 * Base for "the thing this URL points at does not exist". Mapped to 404 by GlobalExceptionHandler.
 */
public abstract class NotFoundException extends RuntimeException {
    protected NotFoundException(String message) {
        super(message);
    }
}
