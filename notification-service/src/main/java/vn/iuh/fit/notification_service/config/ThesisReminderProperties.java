package vn.iuh.fit.notification_service.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;
import vn.iuh.fit.notification_service.model.MailTemplateCode;

@Data
@ConfigurationProperties(prefix = "thesis.reminder")
public class ThesisReminderProperties {

    /**
     * Bật/tắt cron nhắc hạn.
     */
    private boolean enabled = true;

    /**
     * Biểu thức cron, mặc định 6h sáng mỗi ngày.
     */
    private String cron = "0 0 6 * * *";

    /**
     * Danh sách ngày còn lại (hoặc trễ hạn với giá trị âm) sẽ gửi nhắc.
     */
    private List<Integer> warnDays = List.of(30, 14, 7, 3, 1, 0, -3);

    /**
     * Giới hạn quét trước/ sau hạn (ngày).
     */
    private int lookAheadDays = 120;

    /**
     * Danh sách cohort cần quét. Nếu rỗng sẽ bỏ qua job.
     */
    private List<String> cohortIds = List.of();

    /**
     * Gửi email kèm theo in-app.
     */
    private boolean sendEmail = true;

    /**
     * Template email sử dụng cho nhắc hạn.
     */
    private MailTemplateCode emailTemplate = MailTemplateCode.GENERIC_NOTIFICATION;

    /**
     * Subject email mặc định. Có thể override bằng cấu hình.
     */
    private String emailSubject = "Nhắc hạn: %s còn %d ngày";

    /**
     * Kiểu notification type để tiện filter/log.
     */
    private String notificationType = "THESIS_STAGE_REMINDER";
}
