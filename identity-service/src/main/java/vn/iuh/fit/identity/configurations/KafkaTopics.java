package vn.iuh.fit.identity.configurations;

/**
 * @deprecated Use {@link vn.iuh.kafka.topics.KafkaTopics} from common-library instead.
 * This class is kept for backward compatibility but will be removed in future versions.
 */
@Deprecated
public final class KafkaTopics {
    
    /**
     * @deprecated Use {@link vn.iuh.kafka.topics.KafkaTopics#EMAIL_NOTIFICATION} instead.
     */
    @Deprecated
    public static final String EMAIL_NOTIFICATION = vn.iuh.kafka.topics.KafkaTopics.EMAIL_NOTIFICATION;
    
    private KafkaTopics() {
        throw new UnsupportedOperationException("Utility class");
    }
}

