package vn.iuh.fit.notification_service.service.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import vn.iuh.fit.notification_service.dto.NotificationCreateRequest;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.service.NotificationService;
import vn.iuh.kafka.dto.NotificationMessage;
import vn.iuh.kafka.dto.RegistrationPeriodNotificationMessage;
import vn.iuh.kafka.topics.KafkaTopics;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConsumer {
    
    private final NotificationService notificationService;
    
    @KafkaListener(topics = KafkaTopics.NOTIFICATION_CREATE, groupId = "notification-service-group")
    public void handleNotificationCreate(
            @Payload NotificationMessage message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            Acknowledgment acknowledgment) {
        
        try {
            log.info("Received notification create message: type={}, audienceType={}", 
                    message.getType(), message.getAudienceType());
            
            NotificationCreateRequest request = NotificationCreateRequest.builder()
                    .audienceType(AudienceType.valueOf(message.getAudienceType()))
                    .audienceId(message.getAudienceId())
                    .type(message.getType())
                    .category(NotificationCategory.valueOf(message.getCategory()))
                    .documentType(message.getDocumentType())
                    .title(message.getTitle())
                    .content(message.getContent())
                    .payload(message.getPayload())
                    .actionUrl(message.getActionUrl())
                    .createdBy(message.getCreatedBy())
                    .isSystem(message.getIsSystem() != null ? message.getIsSystem() : false)
                    .build();
            
            notificationService.create(request);
            
            acknowledgment.acknowledge();
            log.info("Notification created successfully: type={}", message.getType());
            
        } catch (Exception e) {
            log.error("Error processing notification create message", e);
            throw e;
        }
    }
    
    @KafkaListener(topics = KafkaTopics.REGISTRATION_PERIOD_CREATED, groupId = "notification-service-group")
    public void handleRegistrationPeriodCreated(
            @Payload RegistrationPeriodNotificationMessage message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            Acknowledgment acknowledgment) {
        
        try {
            log.info("Received registration period created message: periodId={}, studentCount={}", 
                    message.getRegistrationPeriodId(), 
                    message.getStudentIds() != null ? message.getStudentIds().size() : 0);
            
            List<NotificationCreateRequest> requests = new ArrayList<>();
            
            if (message.getStudentIds() != null && !message.getStudentIds().isEmpty()) {
                String title = "Đợt đăng ký mới: " + message.getRegistrationPeriodName();
                String content = String.format(
                        "Đợt đăng ký '%s' đã được tạo. Thời gian: %s đến %s. " +
                        "Vui lòng đăng ký đề tài trong thời gian này.",
                        message.getRegistrationPeriodName(),
                        message.getStartDate(),
                        message.getEndDate());
                
                String actionUrl = "/student/registration?periodId=" + message.getRegistrationPeriodId();
                
                for (String studentId : message.getStudentIds()) {
                    NotificationCreateRequest request = NotificationCreateRequest.builder()
                            .audienceType(AudienceType.USER)
                            .audienceId(studentId)
                            .type("REGISTRATION_PERIOD_CREATED")
                            .category(NotificationCategory.REGISTRATION)
                            .title(title)
                            .content(content)
                            .actionUrl(actionUrl)
                            .createdBy(message.getCreatedBy() != null ? message.getCreatedBy().toString() : null)
                            .isSystem(true)
                            .build();
                    
                    requests.add(request);
                }
            }
            
            if (!requests.isEmpty()) {
                notificationService.createBatch(requests);
                log.info("Created {} notifications for registration period", requests.size());
            }
            
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            log.error("Error processing registration period created message", e);
            throw e;
        }
    }
}

