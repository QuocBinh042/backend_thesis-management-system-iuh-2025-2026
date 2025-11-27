package vn.fit.iuh.thesis_service.services.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import vn.iuh.kafka.dto.RegistrationPeriodNotificationMessage;
import vn.iuh.kafka.topics.KafkaTopics;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationKafkaProducer {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public void sendRegistrationPeriodCreated(
            String registrationPeriodId,
            String registrationPeriodName,
            String majorId,
            String cohortId,
            String masterTrack,
            Instant startDate,
            Instant endDate,
            List<String> studentIds,
            List<String> instructorIds,
            UUID createdBy) {
        
        RegistrationPeriodNotificationMessage message = RegistrationPeriodNotificationMessage.builder()
                .registrationPeriodId(registrationPeriodId)
                .registrationPeriodName(registrationPeriodName)
                .eventType("CREATED")
                .majorId(majorId)
                .cohortId(cohortId)
                .masterTrack(masterTrack)
                .startDate(startDate)
                .endDate(endDate)
                .studentIds(studentIds)
                .instructorIds(instructorIds)
                .createdBy(createdBy)
                .timestamp(Instant.now())
                .build();
        
        String key = registrationPeriodId;
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(KafkaTopics.REGISTRATION_PERIOD_CREATED, key, message);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Sent registration period created notification: periodId={}, studentCount={}",
                        registrationPeriodId, studentIds != null ? studentIds.size() : 0);
            } else {
                log.error("Failed to send registration period created notification: periodId={}",
                        registrationPeriodId, ex);
            }
        });
    }
}

