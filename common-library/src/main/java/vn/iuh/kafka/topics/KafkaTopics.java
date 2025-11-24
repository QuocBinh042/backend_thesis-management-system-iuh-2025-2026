package vn.iuh.kafka.topics;

public final class KafkaTopics {
    
    public static final String EMAIL_NOTIFICATION = "email.notification";
    public static final String EMAIL_FORGOT_PASSWORD_OTP = "email.forgot-password-otp";
    public static final String EMAIL_WELCOME = "email.welcome";
    
    public static final String USER_CREATED = "user.created";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_DELETED = "user.deleted";
    
    public static final String PASSWORD_CHANGED = "password.changed";
    public static final String LOGIN_SUCCESS = "login.success";
    public static final String LOGIN_FAILED = "login.failed";
    
    public static final String NOTIFICATION_CREATE = "notification.create";
    public static final String NOTIFICATION_BROADCAST = "notification.broadcast";
    public static final String REGISTRATION_PERIOD_CREATED = "registration.period.created";
    public static final String REGISTRATION_PERIOD_UPDATED = "registration.period.updated";
    
    private KafkaTopics() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}

