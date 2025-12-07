package vn.iuh.fit.document_service.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.exceptions.AuthorizationException;

@Component
public class RequestUserContext {
    public static final String USER_ID_HEADER = "X-User-Id";

    public Optional<String> currentUserId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return Optional.empty();
        }
        HttpServletRequest request = servletAttributes.getRequest();
        if (request == null) {
            return Optional.empty();
        }
        String headerValue = request.getHeader(USER_ID_HEADER);
        if (!StringUtils.hasText(headerValue)) {
            return Optional.empty();
        }
        return Optional.of(headerValue.trim());
    }

    public String requireUserId() {
        return currentUserId()
                .orElseThrow(() -> new AuthorizationException("Bạn cần đăng nhập để thực hiện thao tác này."));
    }
}

















