package io.spring.training.boot.ticket_drop.shared.api;

import io.spring.training.boot.ticket_drop.shared.domain.BusinessRuleViolationException;
import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;
import io.spring.training.boot.ticket_drop.shared.domain.ReferencedEntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

/**
 * One place that turns exceptions into ProblemDetail responses, for every feature.
 * New domain exceptions only need to extend NotFoundException or BusinessRuleViolationException.
 * The base class covers Spring MVC's own exceptions (malformed JSON, bad path variable, unknown URL...).
 * Every response goes through handleExceptionInternal, which adds the traceId.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** One invalid input. field is null when the rule is about the whole body, not one field. */
    public record InvalidField(String field, String message) {
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Object> handleNotFound(NotFoundException ex, WebRequest request) {
        return problem(ex, HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<Object> handleRuleViolation(BusinessRuleViolationException ex, WebRequest request) {
        return problem(ex, HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // A body that points at an org or venue that doesn't exist: the request is well-formed
    // but can't be processed, so 422 rather than 404 (the URL itself exists).
    @ExceptionHandler(ReferencedEntityNotFoundException.class)
    public ResponseEntity<Object> handleReferencedNotFound(ReferencedEntityNotFoundException ex, WebRequest request) {
        return problem(ex, HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), request);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Object> handleInvalidProperty(PropertyReferenceException ex, WebRequest request) {
        return problem(ex, HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    // Anything not handled above is a bug or an outage. The log gets the stack trace,
    // the client gets a generic message plus the traceId to quote when reporting it.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        log.error("Unexpected error", ex);
        return problem(ex, HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side", request);
    }

    // Spring's default only says "Invalid request content", so add which fields are wrong and why.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        List<InvalidField> errors = ex.getBindingResult().getAllErrors().stream()
                .map(GlobalExceptionHandler::toInvalidField)
                .toList();
        ex.getBody().setProperty("errors", errors);
        return handleExceptionInternal(ex, ex.getBody(), headers, status, request);
    }

    // The base class sends every exception it handles through here, and so does problem().
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            problem.setProperty("traceId", MDC.get(CorrelationFilter.MDC_KEY));
        }
        return response;
    }

    private ResponseEntity<Object> problem(Exception ex, HttpStatus status, String detail, WebRequest request) {
        return handleExceptionInternal(ex, ProblemDetail.forStatusAndDetail(status, detail), new HttpHeaders(), status, request);
    }

    private static InvalidField toInvalidField(ObjectError error) {
        String field = error instanceof FieldError fieldError ? fieldError.getField() : null;
        return new InvalidField(field, error.getDefaultMessage());
    }
}
