package com.tovio.api.error;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    record FieldProblem(String field, String message) {}

    @ExceptionHandler
    ResponseEntity<Object> handleExpected(ApiException exception, WebRequest request) {
        var problem = Problems.create(exception.status(), exception.code(), exception.getMessage());
        return createResponseEntity(problem, new HttpHeaders(), exception.status(), request);
    }

    @ExceptionHandler
    ResponseEntity<Object> handleUnexpected(Exception exception, WebRequest request) {
        log.error("Unexpected error", exception);
        var problem = Problems.internalError();
        return createResponseEntity(
                problem, new HttpHeaders(), HttpStatusCode.valueOf(problem.getStatus()), request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<FieldProblem> fields =
                exception.getFieldErrors().stream()
                        .map(e -> new FieldProblem(e.getField(), e.getDefaultMessage()))
                        .toList();
        var problem = Problems.create(status, "VALIDATION_FAILED", "Some fields are not valid.");
        problem.setProperty("errors", fields);
        return createResponseEntity(problem, headers, status, request);
    }

    /** Every handler above and in the parent class ends here. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            Problems.complete(problem, ((ServletWebRequest) request).getRequest());
        }
        return super.createResponseEntity(body, headers, status, request);
    }
}
