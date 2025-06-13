package vn.fit.iuh.thesis_service.domain.value;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.Auditable;
import org.springframework.data.mongodb.core.mapping.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentMilestone.java
 * @date 6/6/2025 11:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StudentMilestone extends Auditable {
    @Field(name = "stage_key")
    private StageKey stageKey;

    @Field(name = "registration_period_id")
    private String registrationPeriodId;

    @Field(name = "original_deadline")
    private Instant originalDeadline;   // hạn gốc

    @Field(name = "current_deadline")
    private Instant currentDeadline;    // hạn hiện hành (cập nhật sau mỗi lần gia hạn)

    private MilestoneStatus status;     // trạng thái chi tiết

    @Field(name = "completion_date")
    private Instant completionDate;     // ngày hoàn thành (nếu có)

    private Boolean notified;           // đã gửi nhắc chưa?

    @Field(name = "remind_before_days")
    private Integer remindBeforeDays;   // số ngày trước deadline để nhắc

    private List<ExtensionRequest> extensions = new ArrayList<>(); // lịch sử gia hạn

    @Field(name = "submission_id")
    private String submissionId;

    private String note;

}
