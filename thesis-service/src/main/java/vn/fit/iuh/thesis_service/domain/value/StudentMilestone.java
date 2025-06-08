package vn.fit.iuh.thesis_service.domain.value;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.Auditable;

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
    private StageKey stageKey;

    private Instant originalDeadline;   // hạn gốc

    private Instant currentDeadline;    // hạn hiện hành (cập nhật sau mỗi lần gia hạn)

    private MilestoneStatus status;     // trạng thái chi tiết

    private Instant completionDate;     // ngày hoàn thành (nếu có)

    private Boolean notified;           // đã gửi nhắc chưa?
    private Integer remindBeforeDays;   // số ngày trước deadline để nhắc

    private List<ExtensionRequest> extensions = new ArrayList<>(); // lịch sử gia hạn

    private String submissionId;
    private String note;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class ExtensionRequest {
        private Instant requestDate;
        private ExtensionStatus status;
        private Instant approvedUntil; // Deadline mới nếu được duyệt
        private String approverId;
        private String reason;
        private String rejectionNote; // Ghi chú từ chối (nếu có)
        private String requestFormId;
        private String additionalProofId;
    }
}
