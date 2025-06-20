package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;
import vn.fit.iuh.thesis_service.domain.value.StageConfig;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortInitializer.java
 * @date 6/8/2025 2:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class CohortInitializer {

    private final CohortRepository cohortRepository;

    public void initCohorts() {
        MilestoneConfig milestoneMasterResearch = createMilestoneConfigForMasterResearch();
        MilestoneConfig milestoneMasterApplication = createMilestoneConfigForMasterApplication();
        MilestoneConfig milestoneDoctoral = createMilestoneConfigForDoctoral();

        List<Cohort> cohorts = List.of(
                Cohort.builder()
                        .id("cohort-master-2025")
                        .name("2022-2024")
                        .intakeYear(2022)
                        .graduationYear(2024)
                        .status(CohortStatus.IN_PROGRESS)
                        .programEntries(List.of(
                                ProgramEntry.builder()
                                        .programVersionId("ver-master-application-01")
                                        .milestoneConfig(milestoneMasterApplication)
                                        .build(),
                                ProgramEntry.builder()
                                        .programVersionId("ver-master-research-01")
                                        .milestoneConfig(milestoneMasterResearch)
                                        .build()
                        ))
                        .build(),

                Cohort.builder()
                        .id("cohort-doctoral-2025")
                        .name("2025-2029")
                        .intakeYear(2025)
                        .graduationYear(2029)
                        .status(CohortStatus.IN_PROGRESS)
                        .programEntries(List.of(
                                ProgramEntry.builder()
                                        .programVersionId("ver-doctoral-01")
                                        .milestoneConfig(milestoneDoctoral)
                                        .build()
                        ))
                        .build()
        );

        cohortRepository.saveAll(cohorts);
    }

    private StageConfig createStageConfig(String label, String startDate, String endDate, boolean isRequired, List<DegreeLevel> appliesTo) {
        return StageConfig.builder()
                .label(label)
                .startDate(startDate)
                .endDate(endDate)
                .isRequired(isRequired)
                .appliesTo(appliesTo)
                .build();
    }

    private MilestoneConfig createMilestoneConfigForMasterResearch() {
        MilestoneConfig config = new MilestoneConfig();
        // Sử dụng LinkedHashMap để bảo toàn thứ tự chèn
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2024-03-01", "2024-03-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2024-03-16", "2024-04-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận văn", "2024-04-16", "2024-05-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_APPROVAL, createStageConfig(
                "Xét duyệt đề cương", "2024-05-16", "2024-06-05", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện đề tài (6 tháng)", "2024-06-06", "2024-12-05", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.EXTENSION, createStageConfig(
                "Gia hạn", "2024-11-15", "2024-11-30", false,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận văn", "2024-12-06", "2024-12-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận văn", "2024-12-16", "2024-12-31", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.FINAL_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2025-01-01", "2025-01-05", true,
                List.of(DegreeLevel.MASTER)));

        return config;
    }

    private MilestoneConfig createMilestoneConfigForMasterApplication() {
        MilestoneConfig config = new MilestoneConfig();
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2024-03-01", "2024-03-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2024-03-16", "2024-04-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận văn", "2024-04-16", "2024-05-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_APPROVAL, createStageConfig(
                "Xét duyệt đề cương", "2024-05-16", "2024-06-05", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện nghiên cứu (3 tháng)", "2024-06-06", "2024-09-05", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.EXTENSION, createStageConfig(
                "Gia hạn", "2024-08-15", "2024-08-31", false,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận văn", "2024-09-06", "2024-09-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận văn", "2024-09-16", "2024-09-30", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.FINAL_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2024-10-01", "2024-10-05", true,
                List.of(DegreeLevel.MASTER)));

        return config;
    }

    private MilestoneConfig createMilestoneConfigForDoctoral() {
        MilestoneConfig config = new MilestoneConfig();
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký Giảng viên hướng dẫn", "2025-06-01", "2025-06-30", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài nghiên cứu", "2025-07-01", "2025-07-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận án", "2025-08-01", "2025-08-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.PROPOSAL_APPROVAL, createStageConfig(
                "Xét duyệt đề cương luận án", "2025-09-01", "2025-09-30", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.RESEARCH_PLAN_SUBMISSION, createStageConfig(
                "Nộp kế hoạch nghiên cứu toàn khóa", "2025-10-01", "2025-10-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.RESEARCH_PLAN_APPROVAL, createStageConfig(
                "Phê duyệt kế hoạch nghiên cứu", "2025-11-01", "2025-11-30", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.DISSERTATION_COMPONENT_REVIEW, createStageConfig(
                "Đánh giá tiểu luận tổng quan và chuyên đề tiến sĩ", "2026-12-01", "2026-12-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL, createStageConfig(
                "Đánh giá luận án cấp đơn vị chuyên môn", "2028-03-01", "2028-03-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.EXTERNAL_REVIEW, createStageConfig(
                "Phản biện độc lập ngoài trường", "2028-04-01", "2028-05-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận án hoàn chỉnh", "2028-05-16", "2028-05-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.SCHOOL_LEVEL_DEFENSE, createStageConfig(
                "Bảo vệ luận án cấp Trường", "2028-06-01", "2028-06-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.FINAL_APPROVAL, createStageConfig(
                "Phê duyệt công nhận học vị Tiến sĩ", "2028-06-16", "2028-06-30", true,
                List.of(DegreeLevel.DOCTORAL)));

        return config;
    }
}
