package com.sporty.bet_settlement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates domain exceptions into RFC 7807 problem-detail responses. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maps unknown event or event market ids to {@code 404 Not Found}.
     *
     * @param e the exception carrying the missing resource id
     * @return a problem detail describing the missing resource
     */
    @ExceptionHandler({EventNotFoundException.class, EventMarketNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Maps disallowed event or event market statuses to {@code 409 Conflict}.
     *
     * @param e the exception carrying the actual and allowed statuses
     * @return a problem detail describing the status conflict
     */
    @ExceptionHandler({EventStatusNotAllowedException.class, EventMarketStatusNotAllowedException.class})
    public ProblemDetail handleStatusNotAllowed(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
