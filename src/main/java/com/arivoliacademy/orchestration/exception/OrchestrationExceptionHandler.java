package com.arivoliacademy.orchestration.exception;

import com.arivoliacademy.maan.core.api.ErrorResponse;
import com.arivoliacademy.maan.web.constants.WebConstants;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Maps Feign transport failures to actionable orchestration error responses.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 15)
public class OrchestrationExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(OrchestrationExceptionHandler.class);

    @ExceptionHandler(DownstreamServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleDownstreamUnavailable(DownstreamServiceUnavailableException exception) {
        log.error("Downstream service unavailable: {}", exception.getMessage());
        ErrorResponse body = ErrorResponse.of(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                exception.getMessage(),
                "ORCH-SERVICE-503"
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeignException(FeignException exception) {
        log.error(
                "Feign transport failure: method={} status={} message={}",
                exception.request() != null ? exception.request().httpMethod() + " " + exception.request().url() : "unknown",
                exception.status(),
                exception.getMessage(),
                exception
        );

        String message = "Downstream service call failed";
        if (exception.request() != null) {
            message += " (" + exception.request().httpMethod() + " " + exception.request().url() + ")";
        }
        if (exception.getMessage() != null && !exception.getMessage().isBlank()) {
            message += ": " + exception.getMessage();
        }

        HttpStatus status = exception.status() > 0
                ? HttpStatus.valueOf(exception.status())
                : HttpStatus.BAD_GATEWAY;

        ErrorResponse body = ErrorResponse.of(
                status.value(),
                status.getReasonPhrase(),
                message,
                WebConstants.ERROR_INTERNAL
        );
        return ResponseEntity.status(status).body(body);
    }
}
