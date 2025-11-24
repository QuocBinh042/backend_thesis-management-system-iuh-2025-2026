package vn.iuh.fit.notification_service.service.kafka;

import java.util.Locale;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.mappers.EmailMessageMapper;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.kafka.dto.EmailNotificationMessage;
import vn.iuh.kafka.dto.ForgotPasswordOtpEmailMessage;
import vn.iuh.kafka.dto.WelcomeEmailMessage;
import vn.iuh.kafka.topics.KafkaTopics;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationConsumer {

    private final MailNotificationService mailNotificationService;
    private final EmailMessageMapper emailMessageMapper;

    /**
     * Consumer for forgot password OTP emails.
     */
    @KafkaListener(
        topics = KafkaTopics.EMAIL_FORGOT_PASSWORD_OTP,
        groupId = "notification-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleForgotPasswordOtpEmail(
            @Payload ForgotPasswordOtpEmailMessage message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        try {
            log.info("Received forgot password OTP email from Kafka - topic: {}, partition: {}, offset: {}, to: {}", 
                topic, partition, offset, message.getEmail());

            EmailNotificationMessage notificationMessage = emailMessageMapper.toEmailNotificationMessage(message);

            EmailSendRequest emailRequest = new EmailSendRequest(
                java.util.List.of(new EmailRecipient(notificationMessage.getTo(), message.getRecipientName())),
                notificationMessage.getSubject(),
                MailAlias.NOREPLY,
                MailTemplateCode.FORGOT_PASSWORD_OTP,
                notificationMessage.getVariables(),
                Locale.forLanguageTag("vi"),
                null,
                java.util.List.of()
            );

            String trackingId = mailNotificationService.sendEmail(emailRequest);
            log.info("Forgot password OTP email sent successfully. Tracking ID: {}, Email: {}", trackingId, message.getEmail());

            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        } catch (Exception e) {
            log.error("Failed to process forgot password OTP email from Kafka - to: {}", message.getEmail(), e);
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }

    /**
     * Consumer for welcome emails.
     * Handles both WelcomeEmailMessage and EmailNotificationMessage (for backward compatibility).
     */
    @KafkaListener(
        topics = KafkaTopics.EMAIL_WELCOME,
        groupId = "notification-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleWelcomeEmail(ConsumerRecord<String, Object> record, Acknowledgment acknowledgment) {
        
        try {
            Object payload = record.value();
            WelcomeEmailMessage message;
            EmailNotificationMessage notificationMessage;
            
            // Handle different payload types using MapStruct mapper
            if (payload instanceof WelcomeEmailMessage) {
                message = (WelcomeEmailMessage) payload;
                notificationMessage = emailMessageMapper.toEmailNotificationMessage(message);
                log.info("Received welcome email from Kafka - topic: {}, partition: {}, offset: {}, to: {}", 
                    record.topic(), record.partition(), record.offset(), message.getEmail());
            } else if (payload instanceof EmailNotificationMessage) {
                // Fallback: convert EmailNotificationMessage to WelcomeEmailMessage format
                EmailNotificationMessage emailMsg = (EmailNotificationMessage) payload;
                log.warn("Received EmailNotificationMessage instead of WelcomeEmailMessage - topic: {}, to: {}. Converting...", 
                    record.topic(), emailMsg.getTo());
                
                message = emailMessageMapper.toWelcomeEmailMessage(emailMsg);
                notificationMessage = emailMessageMapper.toEmailNotificationMessage(message);
            } else if (payload instanceof Map) {
                // Handle Map (when deserializer doesn't deserialize to specific type)
                @SuppressWarnings("unchecked")
                Map<String, Object> mapPayload = (Map<String, Object>) payload;
                log.warn("Received Map payload instead of WelcomeEmailMessage - topic: {}. Converting...", record.topic());
                
                // Try to convert Map to WelcomeEmailMessage using mapper
                try {
                    message = emailMessageMapper.mapToWelcomeEmailMessage(mapPayload);
                    notificationMessage = emailMessageMapper.toEmailNotificationMessage(message);
                } catch (Exception e) {
                    // Fallback: if map doesn't have "email", try "to" (EmailNotificationMessage structure)
                    if (mapPayload.containsKey("to")) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> vars = (Map<String, Object>) mapPayload.getOrDefault("variables", new java.util.HashMap<>());
                        // Create EmailNotificationMessage from map and convert
                        EmailNotificationMessage emailMsg = EmailNotificationMessage.builder()
                            .to((String) mapPayload.get("to"))
                            .subject((String) mapPayload.get("subject"))
                            .variables(vars)
                            .timestamp(mapPayload.get("timestamp") != null ? 
                                (java.time.Instant) mapPayload.get("timestamp") : java.time.Instant.now())
                            .build();
                        message = emailMessageMapper.toWelcomeEmailMessage(emailMsg);
                        notificationMessage = emailMessageMapper.toEmailNotificationMessage(message);
                    } else {
                        throw new IllegalArgumentException("Cannot convert Map payload to WelcomeEmailMessage - missing required fields", e);
                    }
                }
            } else {
                log.error("Unknown payload type for welcome email: {} - payload: {}", 
                    payload != null ? payload.getClass().getName() : "null", payload);
                if (acknowledgment != null) {
                    acknowledgment.acknowledge();
                }
                return;
            }

            EmailSendRequest emailRequest = new EmailSendRequest(
                java.util.List.of(new EmailRecipient(notificationMessage.getTo(), message.getRecipientName())),
                notificationMessage.getSubject(),
                MailAlias.NOREPLY,
                MailTemplateCode.WELCOME_EMAIL,
                notificationMessage.getVariables(),
                Locale.forLanguageTag("vi"),
                null,
                mapAttachments(notificationMessage.getAttachments())
            );

            String trackingId = mailNotificationService.sendEmail(emailRequest);
            log.info("Welcome email sent successfully. Tracking ID: {}, Email: {}", trackingId, message.getEmail());

            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        } catch (Exception e) {
            log.error("Failed to process welcome email from Kafka - topic: {}, partition: {}, offset: {}", 
                record.topic(), record.partition(), record.offset(), e);
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }

    /**
     * Consumer for generic email notifications.
     * All emails are sent using Thymeleaf templates.
     */
    @KafkaListener(
        topics = KafkaTopics.EMAIL_NOTIFICATION,
        groupId = "notification-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleEmailNotification(
            @Payload EmailNotificationMessage message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        try {
            log.info("Received email notification from Kafka - topic: {}, partition: {}, offset: {}, to: {}", 
                topic, partition, offset, message.getTo());

            MailAlias alias = message.getSenderAlias() != null 
                ? MailAlias.valueOf(message.getSenderAlias()) 
                : MailAlias.NOREPLY;

            // Prepare variables for Thymeleaf template
            Map<String, Object> variables = new java.util.HashMap<>();
            if (message.getVariables() != null) {
                variables.putAll(message.getVariables());
            }
            // If body is provided, add it to variables for template rendering
            if (message.getBody() != null && !message.getBody().isEmpty()) {
                variables.put("body", message.getBody());
            }

            // Always use Thymeleaf template for rendering
            java.util.List<vn.iuh.fit.notification_service.dto.AttachmentResource> attachments = new java.util.ArrayList<>();
            if (message.getAttachments() != null) {
                for (vn.iuh.kafka.dto.NotificationAttachment att : message.getAttachments()) {
                    attachments.add(new vn.iuh.fit.notification_service.dto.AttachmentResource(
                            att.getFilename(),
                            att.getMimeType(),
                            att.getData()
                    ));
                }
            }

            EmailSendRequest emailRequest = new EmailSendRequest(
                    java.util.List.of(new EmailRecipient(message.getTo(), null)),
                    message.getSubject(),
                    alias,
                    MailTemplateCode.GENERIC_NOTIFICATION, // Always use Thymeleaf template
                    variables,
                    Locale.forLanguageTag("vi"),
                    null,
                    attachments
            );

            String trackingId = mailNotificationService.sendEmail(emailRequest);
            log.info("Email sent successfully via Kafka using Thymeleaf template. Tracking ID: {}, Email: {}", trackingId, message.getTo());

            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        } catch (Exception e) {
            log.error("Failed to process email notification from Kafka - to: {}", message.getTo(), e);
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }

    private java.util.List<vn.iuh.fit.notification_service.dto.AttachmentResource> mapAttachments(
            java.util.List<vn.iuh.kafka.dto.NotificationAttachment> attachments) {
        java.util.List<vn.iuh.fit.notification_service.dto.AttachmentResource> results = new java.util.ArrayList<>();
        if (attachments == null) {
            return results;
        }
        for (vn.iuh.kafka.dto.NotificationAttachment att : attachments) {
            results.add(new vn.iuh.fit.notification_service.dto.AttachmentResource(
                    att.getFilename(),
                    att.getMimeType(),
                    att.getData()
            ));
        }
        return results;
    }
}
