package vn.iuh.fit.notification_service.enums;

import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum AudienceScope {
    GLOBAL,
    ALL_STUDENTS,
    FACULTY,
    MAJOR,
    COHORT,
    CLASS_GROUP,
    USER_LIST;

    /**
     * Lenient parser for REST / Kafka / gRPC inputs.
     * Accepts legacy values like "USER" and empty strings by mapping to USER_LIST.
     */
    public static AudienceScope parse(String value) {
        if (value == null) {
            return USER_LIST;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return USER_LIST;
        }
        return switch (normalized) {
            case "USER", "USERS", "USER_LIST" -> USER_LIST;
            case "ALL", "ALL_USERS", "EVERYONE" -> GLOBAL;
            default -> AudienceScope.valueOf(normalized);
        };
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AudienceScope from(String value) {
        return parse(value);
    }

    @JsonValue
    public String toValue() {
        return name();
    }
}
