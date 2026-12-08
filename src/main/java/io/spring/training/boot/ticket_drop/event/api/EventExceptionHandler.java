package io.spring.training.boot.ticket_drop.event.api;

import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRuleViolationException;
import io.spring.training.boot.ticket_drop.event.domain.TierNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class EventExceptionHandler {

    @ExceptionHandler(EventNotFoundException.class)
    public ProblemDetail handleNotFound(EventNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(EventRuleViolationException.class)
    public ProblemDetail handleRuleViolation(EventRuleViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(TierNotFoundException.class)
    public ProblemDetail handleTierNotFound(TierNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}