package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageKey.java
 * @date 6/4/2025 12:04 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum StageKey {
    // Chung cho Master & Doctoral
    SUPERVISOR_REGISTRATION("Đăng ký GV hướng dẫn"),
    TOPIC_REGISTRATION("Đăng ký đề tài"),
    PROPOSAL_SUBMISSION("Nộp đề cương"),
    PROPOSAL_APPROVAL("Xét duyệt đề cương"),
    OFFICIAL_ASSIGNMENT("Phân công chính thức"),
    THESIS_EXECUTION("Thực hiện luận văn"),
    EXTENSION("Gia hạn tiến độ"),
    THESIS_SUBMISSION("Nộp luận văn"),
    DEFENSE("Bảo vệ chính thức"),
    FINAL_APPROVAL("Phê duyệt kết quả"),
    TOPIC_ADJUSTMENT("Điều chỉnh đề tài"),

    // Riêng cho Doctoral
    RESEARCH_PLAN_SUBMISSION("Nộp kế hoạch NC"),
    RESEARCH_PLAN_APPROVAL("Phê duyệt kế hoạch"),
    PROGRESS_REPORT1("Báo cáo tiến độ 1"),
    PROGRESS_REPORT2("Báo cáo tiến độ 2"),
    EXTERNAL_REVIEW("Phản biện ngoài trường"),
    SCHOOL_LEVEL_DEFENSE("Bảo vệ cấp trường");

    private final String label;

    public static StageKey fromName(String name) {
        return StageKey.valueOf(name.toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}

