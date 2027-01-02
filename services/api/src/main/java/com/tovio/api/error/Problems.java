package com.tovio.api.error;

import com.tovio.api.correlation.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

final class Problems {

    static final String CODE = "code";

    private Problems() {}

    static ProblemDetail create(HttpStatusCode status, String code, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty(CODE, code);
        return problem;
    }

    static ProblemDetail internalError() {
        return create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Something went wrong. Please try again.");
    }

    /** Adds the fields that every error carries, and a code if nothing more specific is set. */
    static ProblemDetail complete(ProblemDetail problem, HttpServletRequest request) {
        var properties = problem.getProperties();
        if (properties == null || !properties.containsKey(CODE)) {
            problem.setProperty(CODE, codeFor(problem.getStatus()));
        }
        problem.setProperty("correlationId", CorrelationIdFilter.currentId(request));
        return problem;
    }

    private static String codeFor(int status) {
        var known = HttpStatus.resolve(status);
        return known == null ? "HTTP_" + status : known.name();
    }
}
