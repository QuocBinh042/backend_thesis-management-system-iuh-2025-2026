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
    //Chung cho thạc sĩ và tiến sĩ
    INSTRUCTOR_REGISTRATION("Đăng ký Giảng viên hướng dẫn"),
    TOPIC_REGISTRATION("Đăng ký đề tài nghiên cứu"),
    PROPOSAL_SUBMISSION("Nộp đề cương luận văn/luận án"),
    PROPOSAL_APPROVAL("Xét duyệt đề cương"),
    OFFICIAL_ASSIGNMENT("Phân công chính thức"),
    THESIS_EXECUTION("Thực hiện nghiên cứu luận văn/luận án"),
    EXTENSION("Gia hạn tiến độ nghiên cứu"),
    THESIS_SUBMISSION("Nộp luận văn/luận án hoàn chỉnh"),
    DEFENSE("Bảo vệ luận văn/luận án trước hội đồng"),
    FINAL_APPROVAL("Phê duyệt kết quả bảo vệ"),
    TOPIC_ADJUSTMENT("Điều chỉnh, thay đổi đề tài nghiên cứu"),

    //Riêng tiến sĩ
    RESEARCH_PLAN_SUBMISSION("Nộp kế hoạch nghiên cứu toàn khóa"),
    RESEARCH_PLAN_APPROVAL("Phê duyệt kế hoạch nghiên cứu"),
    DISSERTATION_COMPONENT_REVIEW("Đánh giá tiểu luận tổng quan và chuyên đề tiến sĩ"),
    EVALUATION_AT_DEPARTMENT_LEVEL("Đánh giá luận án cấp đơn vị chuyên môn"),
    EXTERNAL_REVIEW("Phản biện độc lập"),
    SCHOOL_LEVEL_DEFENSE("Bảo vệ luận án cấp Trường");

    private final String label;

    public static StageKey fromName(String name) {
        return StageKey.valueOf(name.toUpperCase());
    }

}
