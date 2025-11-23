package vn.iuh.kafka.topics;

/**
 * Centralized Kafka topics management for the entire system.
 * All Kafka topics should be defined here for easy maintenance and consistency.
 * 
 * @author IUH Software Development Team
 * @version 1.0
 */
public final class KafkaTopics {
    
    // Email notification topics
    public static final String EMAIL_NOTIFICATION = "email.notification";
    public static final String EMAIL_FORGOT_PASSWORD_OTP = "email.forgot-password-otp";
    public static final String EMAIL_WELCOME = "email.welcome";
    
    // User lifecycle events
    public static final String USER_CREATED = "user.created";
    public static final String USER_UPDATED = "user.updated";
    public static final String USER_DELETED = "user.deleted";
    
    // Authentication events
    public static final String PASSWORD_CHANGED = "password.changed";
    public static final String LOGIN_SUCCESS = "login.success";
    public static final String LOGIN_FAILED = "login.failed";
    
    private KafkaTopics() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}


