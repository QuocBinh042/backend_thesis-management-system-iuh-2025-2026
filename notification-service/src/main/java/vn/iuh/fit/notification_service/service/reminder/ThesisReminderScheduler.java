package vn.iuh.fit.notification_service.service.reminder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import vn.iuh.fit.notification_service.config.ThesisReminderProperties;
import vn.iuh.fit.notification_service.dto.NotificationDispatchRequest;
import vn.iuh.fit.notification_service.enums.AudienceScope;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.service.NotificationService;
import vn.iuh.fit.notification_service.service.grpc.CohortGrpcClient;
import vn.iuh.fit.notification_service.service.grpc.CohortGrpcClient.StageDeadlineInfo;
import vn.iuh.fit.notification_service.service.grpc.StudentGrpcClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class ThesisReminderScheduler {

    private final ThesisReminderProperties properties;
    private final CohortGrpcClient cohortGrpcClient;
    private final StudentGrpcClient studentGrpcClient;
    private final NotificationService notificationService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Scheduled(cron = "${thesis.reminder.cron:0 0 6 * * *}")
    public void run() {
        if (!properties.isEnabled()) {
            return;
        }
        List<String> cohortIds = sanitize(properties.getCohortIds());
        if (CollectionUtils.isEmpty(cohortIds)) {
            log.warn("Thesis reminder skipped because no cohortIds configured");
            return;
        }

        LocalDate today = LocalDate.now();
        for (String cohortId : cohortIds) {
            try {
                handleCohort(cohortId, today);
            } catch (Exception ex) {
                log.error("Failed to process reminder for cohort {}: {}", cohortId, ex.getMessage(), ex);
            }
        }
    }

    private void handleCohort(String cohortId, LocalDate today) {
        Map<String, StageDeadlineInfo> deadlines = cohortGrpcClient.getStageDeadlines(cohortId);
        if (deadlines.isEmpty()) {
            log.warn("No stage timings found for cohort {}", cohortId);
            return;
        }

        List<String> studentIds = studentGrpcClient.getByCohortIds(List.of(cohortId));
        if (studentIds.isEmpty()) {
            log.info("No students found for cohort {}, skip reminders", cohortId);
            return;
        }

        for (StageDeadlineInfo info : deadlines.values()) {
            if (info.dueDate() == null) {
                continue;
            }

            long daysLeft = ChronoUnit.DAYS.between(today, info.dueDate());
            if (!properties.getWarnDays().contains((int) daysLeft)) {
                continue;
            }
            if (Math.abs(daysLeft) > properties.getLookAheadDays()) {
                continue;
            }

            NotificationDispatchRequest request = buildRequest(cohortId, info, daysLeft, studentIds);
            long created = notificationService.dispatch(request);
            log.info("Reminder sent for cohort {}, stage {}, created notifications: {}", cohortId, info.stageKey(),
                    created);
        }
    }

    private NotificationDispatchRequest buildRequest(String cohortId, StageDeadlineInfo info, long daysLeft,
            List<String> studentIds) {
        String title = String.format("Nhắc hạn: %s", info.label());
        String content = String.format("Mốc \"%s\" sẽ %s hạn vào ngày %s (%d ngày).",
                info.label(),
                daysLeft < 0 ? "đã quá" : "đến",
                info.dueDate().format(DATE_FMT),
                daysLeft);

        Map<String, Object> payload = new HashMap<>();
        payload.put("cohortId", cohortId);
        payload.put("stageKey", info.stageKey());
        payload.put("stageLabel", info.label());
        payload.put("dueDate", info.dueDate().format(DATE_FMT));
        payload.put("daysLeft", daysLeft);
        payload.put("note", info.note());

        Map<String, Object> emailVariables = new HashMap<>(payload);
        emailVariables.put("title", title);
        emailVariables.put("content", content);

        return NotificationDispatchRequest.builder()
                .audienceScope(AudienceScope.USER_LIST)
                .scopeIds(new ArrayList<>(studentIds))
                .targetAudienceType("USER")
                .type(properties.getNotificationType())
                .category(NotificationCategory.THESIS)
                .title(title)
                .content(content)
                .payload(payload)
                .actionUrl(null)
                .isSystem(true)
                .sendEmail(properties.isSendEmail())
                .emailSubject(String.format(properties.getEmailSubject(), info.label(), daysLeft))
                .emailTemplate(resolveTemplate())
                .emailVariables(emailVariables)
                .build();
    }

    private MailTemplateCode resolveTemplate() {
        return properties.getEmailTemplate() != null ? properties.getEmailTemplate()
                : MailTemplateCode.GENERIC_NOTIFICATION;
    }

    private List<String> sanitize(List<String> cohortIds) {
        if (cohortIds == null) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String id : cohortIds) {
            if (id != null && !id.isBlank()) {
                result.add(id.trim());
            }
        }
        return result;
    }
}
