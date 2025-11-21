package vn.iuh.fit.identity.configurations;

public final class KafkaTopics {
    
    public static final String USER_CREATED = "user.created";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_DELETED = "user.deleted";
    public static final String PASSWORD_CHANGED = "password.changed";
    public static final String LOGIN_SUCCESS = "login.success";
    public static final String LOGIN_FAILED = "login.failed";
    public static final String EMAIL_NOTIFICATION = "email.notification";
    
    private KafkaTopics() {
        throw new UnsupportedOperationException("Utility class");
    }
}

