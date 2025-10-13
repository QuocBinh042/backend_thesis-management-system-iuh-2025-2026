package vn.iuh.fit.document_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;

public class AuthorizationException extends RuntimeException {
    private final String errorCode;

    public AuthorizationException(String message) {
        super(message);
        this.errorCode = "AUTHORIZATION_FAILED";
    }

    public AuthorizationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public ProblemDetail toProblemDetail() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                getMessage());
        problemDetail.setTitle("Authorization Failed");
        problemDetail.setProperty("errors", List.of(errorCode));

        return problemDetail;
    }
}
