package io.spring.training.boot.ticket_drop.event.api;

import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRuleViolationException;
import io.spring.training.boot.ticket_drop.event.domain.ReferencedEntityNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.TierNotFoundException;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationNotFoundException;
import org.springframework.data.core.PropertyReferenceException;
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

    // A body that points at an org or venue that doesn't exist: the request is well-formed
    // but can't be processed, so 422 rather than 404 (the URL itself exists).
    @ExceptionHandler(ReferencedEntityNotFoundException.class)
    public ProblemDetail handleReferencedNotFound(RuntimeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(422), ex.getMessage());
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleInvalidProperty(PropertyReferenceException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(OrganizationNotFoundException.class)
    public ProblemDetail handleOrganizationNotFound(OrganizationNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}