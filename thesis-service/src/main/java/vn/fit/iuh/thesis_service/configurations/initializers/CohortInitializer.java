package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.*;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;
import vn.fit.iuh.thesis_service.domain.value.StageConfig;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;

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
        MilestoneConfig milestoneMasterResearch = createMilestoneConfigForMaster();
        MilestoneConfig milestoneMasterApplication = createMilestoneConfigForMaster();
        MilestoneConfig milestoneDoctoral = createMilestoneConfigForDoctoral();

        Cohort cohortMasterResearch = new Cohort();
        cohortMasterResearch.setId("cohort-master-research-2025");
        cohortMasterResearch.setProgramVersionId("ver-master-research-01");
        cohortMasterResearch.setName("Khóa 2025 - Thạc sĩ Nghiên cứu");
        cohortMasterResearch.setIntakeYear(2025);
        cohortMasterResearch.setGraduationYear(2027);
        cohortMasterResearch.setMilestoneConfig(milestoneMasterResearch);

        Cohort cohortMasterApplication = new Cohort();
        cohortMasterApplication.setId("cohort-master-application-2025");
        cohortMasterApplication.setProgramVersionId("ver-master-application-01");
        cohortMasterApplication.setName("Khóa 2025 - Thạc sĩ Ứng dụng");
        cohortMasterApplication.setIntakeYear(2025);
        cohortMasterApplication.setGraduationYear(2027);
        cohortMasterApplication.setMilestoneConfig(milestoneMasterApplication);

        Cohort cohortDoctoral = new Cohort();
        cohortDoctoral.setId("cohort-doctoral-2025");
        cohortDoctoral.setProgramVersionId("ver-doctoral-01");
        cohortDoctoral.setName("Khóa 2025 - Tiến sĩ");
        cohortDoctoral.setIntakeYear(2025);
        cohortDoctoral.setGraduationYear(2029);
        cohortDoctoral.setMilestoneConfig(milestoneDoctoral);

        cohortRepository.saveAll(List.of(cohortMasterResearch, cohortMasterApplication, cohortDoctoral));
    }

    private StageConfig createStageConfig(String label, String startDate, String endDate, boolean isRequired, List<DegreeLevel> appliesTo) {
        StageConfig stageConfig = new StageConfig();
        stageConfig.setLabel(label);
        stageConfig.setStartDate(startDate);
        stageConfig.setEndDate(endDate);
        stageConfig.setRequired(isRequired);
        stageConfig.setAppliesTo(appliesTo);
        return stageConfig;
    }

    private MilestoneConfig createMilestoneConfigForMaster() {
        MilestoneConfig config = new MilestoneConfig();

        config.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2025-01-01", "2025-01-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2025-01-16", "2025-01-31", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận văn", "2025-02-01", "2025-02-28", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.PROPOSAL_APPROVAL, createStageConfig(
                "Xét duyệt đề cương", "2025-03-01", "2025-03-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện nghiên cứu (6 tháng)", "2025-03-16", "2025-09-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.EXTENSION, createStageConfig(
                "Gia hạn", "2025-08-01", "2025-08-15", false,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận văn", "2025-09-16", "2025-09-30", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận văn", "2025-10-01", "2025-10-15", true,
                List.of(DegreeLevel.MASTER)));

        config.getStageConfigs().put(StageKey.FINAL_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2025-10-16", "2025-10-20", true,
                List.of(DegreeLevel.MASTER)));

        return config;
    }

    private MilestoneConfig createMilestoneConfigForDoctoral() {
        MilestoneConfig config = new MilestoneConfig();

        config.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2025-01-01", "2025-01-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2025-01-16", "2025-01-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.RESEARCH_PLAN_SUBMISSION, createStageConfig(
                "Nộp kế hoạch nghiên cứu toàn khóa", "2025-05-16", "2025-06-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.RESEARCH_PLAN_APPROVAL, createStageConfig(
                "Phê duyệt kế hoạch nghiên cứu", "2025-06-16", "2025-07-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.PROGRESS_REPORT1, createStageConfig(
                "Báo cáo tiến độ lần 1", "2025-10-01", "2025-10-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.PROGRESS_REPORT2, createStageConfig(
                "Báo cáo tiến độ lần 2", "2026-03-01", "2026-03-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.EXTERNAL_REVIEW, createStageConfig(
                "Phản biện độc lập", "2026-06-01", "2026-06-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận án", "2026-06-16", "2026-07-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận án", "2026-07-16", "2026-07-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.SCHOOL_LEVEL_DEFENSE, createStageConfig(
                "Bảo vệ luận án cấp Trường", "2026-08-01", "2026-08-15", true,
                List.of(DegreeLevel.DOCTORAL)));

        config.getStageConfigs().put(StageKey.PROPOSAL_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2026-08-16", "2026-08-31", true,
                List.of(DegreeLevel.DOCTORAL)));

        return config;
    }
}
