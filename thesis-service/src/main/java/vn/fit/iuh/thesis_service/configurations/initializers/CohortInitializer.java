package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;
import vn.fit.iuh.thesis_service.domain.value.StageConfig;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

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
    private final ProgramVersionRepository programVersionRepository;

    public void initCohorts() {
        MilestoneConfig milestoneMasterResearch = createMilestoneConfigForMasterResearch();
        MilestoneConfig milestoneMasterApplication = createMilestoneConfigForMasterApplication();
        MilestoneConfig milestoneDoctoral = createMilestoneConfigForDoctoral();

        // Fetch ProgramVersion IDs from MongoDB
        String masterApplicationId = getProgramVersionId(DegreeLevel.MASTER, MasterTrack.APPLICATION, "2022-2024");
        String masterResearchId = getProgramVersionId(DegreeLevel.MASTER, MasterTrack.RESEARCH, "2022-2024");
        String doctoralId = getProgramVersionId(DegreeLevel.DOCTORAL, null, "2025-2029");

        List<Cohort> cohorts = List.of(
                Cohort.builder()
                        .name("2022-2024")
                        .intakeYear(2022)
                        .graduationYear(2024)
                        .status(CohortStatus.IN_PROGRESS)
                        .programEntries(List.of(
                                ProgramEntry.builder()
                                        .programVersionId(masterApplicationId)
                                        .milestoneConfig(milestoneMasterApplication)
                                        .build(),
                                ProgramEntry.builder()
                                        .programVersionId(masterResearchId)
                                        .milestoneConfig(milestoneMasterResearch)
                                        .build()
                        ))
                        .build(),

                Cohort.builder()
                        .name("2025-2029")
                        .intakeYear(2025)
                        .graduationYear(2029)
                        .status(CohortStatus.IN_PROGRESS)
                        .programEntries(List.of(
                                ProgramEntry.builder()
                                        .programVersionId(doctoralId)
                                        .milestoneConfig(milestoneDoctoral)
                                        .build()
                        ))
                        .build()
        );

        cohortRepository.saveAll(cohorts);
    }

    private String getProgramVersionId(DegreeLevel degreeLevel, MasterTrack track, String intakePeriod) {
        Optional<ProgramVersion> versionOpt = programVersionRepository.findAll().stream()
                .filter(v -> v.getDegreeLevel() == degreeLevel)
                .filter(v -> (track == null && v.getTrack() == null) || (track != null && track.equals(v.getTrack())))
                .filter(v -> intakePeriod.equals(v.getIntakePeriod()))
                .findFirst();
        return versionOpt.map(ProgramVersion::getId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy ProgramVersion phù hợp cho " + degreeLevel + ", " + track + ", " + intakePeriod));
    }

    private StageConfig createStageConfig(String label, LocalDate startDate, LocalDate endDate, boolean isRequired, List<DegreeLevel> appliesTo) {
        return StageConfig.builder()
                .label(label)
                .startDate(startDate)
                .endDate(endDate)
                .required(isRequired)
                .appliesTo(appliesTo)
                .build();
    }

    private MilestoneConfig createMilestoneConfigForMasterResearch() {
        MilestoneConfig config = new MilestoneConfig();
        // Sử dụng LinkedHashMap để bảo toàn thứ tự chèn
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(
            StageKey.SUPERVISOR_REGISTRATION,
            createStageConfig(
                "Đăng ký người hướng dẫn",
                LocalDate.parse("2024-03-01"),
                LocalDate.parse("2024-03-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.TOPIC_REGISTRATION,
            createStageConfig(
                "Đăng ký đề tài",
                LocalDate.parse("2024-03-16"),
                LocalDate.parse("2024-04-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_SUBMISSION,
            createStageConfig(
                "Nộp đề cương luận văn",
                LocalDate.parse("2024-04-16"),
                LocalDate.parse("2024-05-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_APPROVAL,
            createStageConfig(
                "Xét duyệt đề cương",
                LocalDate.parse("2024-05-16"),
                LocalDate.parse("2024-06-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.THESIS_EXECUTION,
            createStageConfig(
                "Thực hiện đề tài (6 tháng)",
                LocalDate.parse("2024-06-06"),
                LocalDate.parse("2024-12-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.EXTENSION,
            createStageConfig(
                "Gia hạn",
                LocalDate.parse("2024-11-15"),
                LocalDate.parse("2024-11-30"),
                false,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.THESIS_SUBMISSION,
            createStageConfig(
                "Nộp luận văn",
                LocalDate.parse("2024-12-06"),
                LocalDate.parse("2024-12-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.DEFENSE,
            createStageConfig(
                "Bảo vệ luận văn",
                LocalDate.parse("2024-12-16"),
                LocalDate.parse("2024-12-31"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.FINAL_APPROVAL,
            createStageConfig(
                "Lưu kết quả bảo vệ",
                LocalDate.parse("2025-01-01"),
                LocalDate.parse("2025-01-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        return config;
    }

    private MilestoneConfig createMilestoneConfigForMasterApplication() {
        MilestoneConfig config = new MilestoneConfig();
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(
            StageKey.SUPERVISOR_REGISTRATION,
            createStageConfig(
                "Đăng ký người hướng dẫn",
                LocalDate.parse("2024-03-01"),
                LocalDate.parse("2024-03-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.TOPIC_REGISTRATION,
            createStageConfig(
                "Đăng ký đề tài",
                LocalDate.parse("2024-03-16"),
                LocalDate.parse("2024-04-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_SUBMISSION,
            createStageConfig(
                "Nộp đề cương luận văn",
                LocalDate.parse("2024-04-16"),
                LocalDate.parse("2024-05-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_APPROVAL,
            createStageConfig(
                "Xét duyệt đề cương",
                LocalDate.parse("2024-05-16"),
                LocalDate.parse("2024-06-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.THESIS_EXECUTION,
            createStageConfig(
                "Thực hiện nghiên cứu (3 tháng)",
                LocalDate.parse("2024-06-06"),
                LocalDate.parse("2024-09-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.EXTENSION,
            createStageConfig(
                "Gia hạn",
                LocalDate.parse("2024-08-15"),
                LocalDate.parse("2024-08-31"),
                false,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.THESIS_SUBMISSION,
            createStageConfig(
                "Nộp luận văn",
                LocalDate.parse("2024-09-06"),
                LocalDate.parse("2024-09-15"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.DEFENSE,
            createStageConfig(
                "Bảo vệ luận văn",
                LocalDate.parse("2024-09-16"),
                LocalDate.parse("2024-09-30"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        config.getStageConfigs().put(
            StageKey.FINAL_APPROVAL,
            createStageConfig(
                "Lưu kết quả bảo vệ",
                LocalDate.parse("2024-10-01"),
                LocalDate.parse("2024-10-05"),
                true,
                List.of(DegreeLevel.MASTER)
            )
        );

        return config;
    }

    private MilestoneConfig createMilestoneConfigForDoctoral() {
        MilestoneConfig config = new MilestoneConfig();
        config.setStageConfigs(new LinkedHashMap<StageKey, StageConfig>());

        config.getStageConfigs().put(
            StageKey.SUPERVISOR_REGISTRATION,
            createStageConfig(
                "Đăng ký Giảng viên hướng dẫn",
                LocalDate.parse("2025-06-01"),
                LocalDate.parse("2025-06-30"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.TOPIC_REGISTRATION,
            createStageConfig(
                "Đăng ký đề tài nghiên cứu",
                LocalDate.parse("2025-07-01"),
                LocalDate.parse("2025-07-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_SUBMISSION,
            createStageConfig(
                "Nộp đề cương luận án",
                LocalDate.parse("2025-08-01"),
                LocalDate.parse("2025-08-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.PROPOSAL_APPROVAL,
            createStageConfig(
                "Xét duyệt đề cương luận án",
                LocalDate.parse("2025-09-01"),
                LocalDate.parse("2025-09-30"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.RESEARCH_PLAN_SUBMISSION,
            createStageConfig(
                "Nộp kế hoạch nghiên cứu toàn khóa",
                LocalDate.parse("2025-10-01"),
                LocalDate.parse("2025-10-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.RESEARCH_PLAN_APPROVAL,
            createStageConfig(
                "Phê duyệt kế hoạch nghiên cứu",
                LocalDate.parse("2025-11-01"),
                LocalDate.parse("2025-11-30"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.DISSERTATION_COMPONENT_REVIEW,
            createStageConfig(
                "Đánh giá tiểu luận tổng quan và chuyên đề tiến sĩ",
                LocalDate.parse("2026-12-01"),
                LocalDate.parse("2026-12-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.EVALUATION_AT_DEPARTMENT_LEVEL,
            createStageConfig(
                "Đánh giá luận án cấp đơn vị chuyên môn",
                LocalDate.parse("2028-03-01"),
                LocalDate.parse("2028-03-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.EXTERNAL_REVIEW,
            createStageConfig(
                "Phản biện độc lập ngoài trường",
                LocalDate.parse("2028-04-01"),
                LocalDate.parse("2028-05-15"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.THESIS_SUBMISSION,
            createStageConfig(
                "Nộp luận án hoàn chỉnh",
                LocalDate.parse("2028-05-16"),
                LocalDate.parse("2028-05-31"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.SCHOOL_LEVEL_DEFENSE,
            createStageConfig(
                "Bảo vệ luận án cấp Trường",
                LocalDate.parse("2028-06-01"),
                LocalDate.parse("2028-06-15"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        config.getStageConfigs().put(
            StageKey.FINAL_APPROVAL,
            createStageConfig(
                "Phê duyệt công nhận học vị Tiến sĩ",
                LocalDate.parse("2028-06-16"),
                LocalDate.parse("2028-06-30"),
                true,
                List.of(DegreeLevel.DOCTORAL)
            )
        );

        return config;
    }
}