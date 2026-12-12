package com.thriveq.crm.leads_api.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    
    @ExceptionHandler(ApplicationException.class)
    public ProblemDetail handleApplicationException(ApplicationException ex) {

        HttpStatus status = switch (ex.getErrorCode()) {

            case LEAD_NOT_FOUND ->
                HttpStatus.NOT_FOUND;

            default ->
                HttpStatus.INTERNAL_SERVER_ERROR;
        };

        if (status.is5xxServerError()) {
            log.error("Application failure: {}",
                    ex.getErrorCode(), ex);
        }

        ProblemDetail problem =
            ProblemDetail.forStatusAndDetail(
                status,
                status == HttpStatus.INTERNAL_SERVER_ERROR
                    ? "An unexpected error occurred"
                    : ex.getMessage()
            );

        problem.setTitle(status.getReasonPhrase());

        problem.setProperty(
            "errorCode",
            ex.getErrorCode().name()
        );

        problem.setProperty(
            "timestamp",
            Instant.now()
        );

        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {
        log.error("Unexpected application failure", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occured");
        problem.setProperty(
            "errorCode",
            "INTERNAL_SERVER_ERROR"
        );

        problem.setProperty(
            "timestamp",
            Instant.now()
        );

        return problem;
    }
}
