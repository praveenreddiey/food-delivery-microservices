package com.fooddelivery.restaurant.common.error;

import com.fooddelivery.restaurant.common.logging.TraceIdFilter;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** The only place that builds error responses (RFC 9457 Problem Details). */
@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String PROBLEM_TYPE_BASE = "https://fooddelivery.example/problems/";
    private static final String CODE = "code";
    private static final String TRACE_ID = "traceId";
    private static final String ERRORS = "errors";

    record FieldProblem(String field, String message) {
    }

    @ExceptionHandler(ApplicationException.class)
    ResponseEntity<ProblemDetail> handleApplicationException(ApplicationException exception) {
        log.info("Request failed with {}: {}", exception.errorCode(), exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(exception.httpStatus(), exception.getMessage());
        describe(problem, exception.errorCode());
        return ResponseEntity.status(exception.httpStatus()).body(problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "The request could not be completed. Quote the traceId when reporting this.");
        describe(problem, RestaurantErrorCode.INTERNAL_ERROR);
        return ResponseEntity.internalServerError().body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldProblem> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldProblem(error.getField(), error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(validationProblem(errors));
    }

    /** Raised for invalid query parameters, such as a page size above the limit. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        List<FieldProblem> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error -> new FieldProblem(
                        result.getMethodParameter().getParameterName(), error.getDefaultMessage())))
                .toList();
        return ResponseEntity.badRequest().body(validationProblem(errors));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "The body is not valid JSON or has a value of the wrong type. Compare it with the API contract.");
        describe(problem, RestaurantErrorCode.MALFORMED_REQUEST);
        return ResponseEntity.badRequest().body(problem);
    }

    // Everything else Spring rejects itself (wrong method, bad UUID, ...) gets the same fields.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(exception, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            describe(problem, RestaurantErrorCode.REQUEST_REJECTED);
        }
        return response;
    }

    private ProblemDetail validationProblem(List<FieldProblem> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "One or more fields are invalid; see 'errors'.");
        describe(problem, RestaurantErrorCode.VALIDATION_FAILED);
        problem.setProperty(ERRORS, errors);
        return problem;
    }

    private static void describe(ProblemDetail problem, RestaurantErrorCode errorCode) {
        String slug = errorCode.name().toLowerCase(Locale.ROOT).replace('_', '-');
        problem.setType(URI.create(PROBLEM_TYPE_BASE + slug));
        problem.setTitle(errorCode.title());
        problem.setProperty(CODE, errorCode.name());
        problem.setProperty(TRACE_ID, MDC.get(TraceIdFilter.MDC_KEY));
    }
}
