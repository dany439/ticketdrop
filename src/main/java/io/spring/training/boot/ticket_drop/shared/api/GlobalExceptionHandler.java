package io.spring.training.boot.ticket_drop.shared.api;

import io.spring.training.boot.ticket_drop.shared.domain.BusinessRuleViolationException;
import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;
import io.spring.training.boot.ticket_drop.shared.domain.ReferencedEntityNotFoundException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * One place that turns domain exceptions into ProblemDetail responses, for every feature.
 * New exceptions only need to extend NotFoundException or BusinessRuleViolationException.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ProblemDetail handleRuleViolation(BusinessRuleViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    // A body that points at an org or venue that doesn't exist: the request is well-formed
    // but can't be processed, so 422 rather than 404 (the URL itself exists).
    @ExceptionHandler(ReferencedEntityNotFoundException.class)
    public ProblemDetail handleReferencedNotFound(ReferencedEntityNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleInvalidProperty(PropertyReferenceException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }
}
