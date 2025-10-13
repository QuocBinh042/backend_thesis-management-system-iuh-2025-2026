package vn.iuh.fit.document_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;
import java.util.Map;

public class ValidationException extends RuntimeException {
    private final List<Map<String, String>> errors;

    public ValidationException(String message, List<Map<String, String>> errors) {
        super(message);
        this.errors = errors;
    }

    public ValidationException(String message) {
        super(message);
        this.errors = null;
    }

    public ProblemDetail toProblemDetail() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                getMessage());
        problemDetail.setTitle("Validation Error");
        problemDetail.setProperty("errors", errors);

        return problemDetail;
    }
}
