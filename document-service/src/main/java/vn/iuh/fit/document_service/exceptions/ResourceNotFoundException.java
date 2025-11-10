package vn.iuh.fit.document_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import java.util.List;

public class ResourceNotFoundException extends RuntimeException {
    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public ProblemDetail toProblemDetail() {
        String detail = resourceName != null && fieldName != null
                ? String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue)
                : getMessage();

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                detail);
        problemDetail.setTitle("Resource Not Found");
        problemDetail.setProperty("errors", List.of("RESOURCE_NOT_FOUND"));
        if (resourceName != null) {
            problemDetail.setProperty("resourceName", resourceName);
        }
        if (fieldName != null) {
            problemDetail.setProperty("fieldName", fieldName);
        }
        if (fieldValue != null) {
            problemDetail.setProperty("fieldValue", fieldValue);
        }

        return problemDetail;
    }
}
