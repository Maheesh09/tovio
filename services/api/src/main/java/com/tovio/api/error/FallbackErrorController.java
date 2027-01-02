package com.tovio.api.error;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Formats errors raised outside controllers, such as in filters, which the handler never sees. */
@RestController
class FallbackErrorController implements ErrorController {

    @RequestMapping("/error")
    ResponseEntity<ProblemDetail> error(HttpServletRequest request) {
        var problem = Problems.complete(problemFor(request), request);
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    private static ProblemDetail problemFor(HttpServletRequest request) {
        var status = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (status == null) {
            // Somebody opened /error directly.
            return ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        }
        return status >= 500 ? Problems.internalError() : ProblemDetail.forStatus(status);
    }
}
