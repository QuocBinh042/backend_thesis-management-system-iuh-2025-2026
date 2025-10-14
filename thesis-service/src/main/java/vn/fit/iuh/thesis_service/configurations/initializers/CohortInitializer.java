package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo;
import vn.fit.iuh.thesis_service.domain.academic.StageTiming;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

@Slf4j
@Component
@RequiredArgsConstructor
public class CohortInitializer {

    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;

    public void initCohorts() {
        // cohortRepository.deleteAll();
        // log.info("Cleared existing cohort data");

        String masterApplicationId = getProgramVersionId(DegreeLevel.MASTER, MasterTrack.APPLICATION);
        String masterResearchId = getProgramVersionId(DegreeLevel.MASTER, MasterTrack.RESEARCH);
        String doctoralId = getProgramVersionId(DegreeLevel.DOCTORAL, null);

        List<Cohort> cohorts = List.of(
                Cohort.builder()
                        .name("2024-2026")
                        .intakeYear(2024)
                        .graduationYear(2026)
                        .batch(1)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterApplicationId)
                                        .stageTimings(createStageTimingsForMasterApplication(2024))
                                        .build(),
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterResearchId)
                                        .stageTimings(createStageTimingsForMasterResearch(2024))
                                        .build()
                        ))
                        .build(),

                Cohort.builder()
                        .name("2025-2027")
                        .intakeYear(2025)
                        .graduationYear(2027)
                        .batch(2)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterApplicationId)
                                        .stageTimings(createStageTimingsForMasterApplication(2025))
                                        .build(),
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterResearchId)
                                        .stageTimings(createStageTimingsForMasterResearch(2025))
                                        .build()
                        ))
                        .build(),

                Cohort.builder()
                        .name("2026-2028")
                        .intakeYear(2026)
                        .graduationYear(2028)
                        .batch(3)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterApplicationId)
                                        .stageTimings(createStageTimingsForMasterApplication(2026))
                                        .build(),
                                ProgramVersionInfo.builder()
                                        .programVersionId(masterResearchId)
                                        .stageTimings(createStageTimingsForMasterResearch(2026))
                                        .build()
                        ))
                        .build(),

                Cohort.builder()
                        .name("2023-2027")
                        .intakeYear(2023)
                        .graduationYear(2027)
                        .batch(1)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(ProgramVersionInfo.builder()
                                .programVersionId(doctoralId)
                                .stageTimings(createStageTimingsForDoctoral(2023))
                                .build()))
                        .build(),

                Cohort.builder()
                        .name("2024-2028")
                        .intakeYear(2024)
                        .graduationYear(2028)
                        .batch(2)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(ProgramVersionInfo.builder()
                                .programVersionId(doctoralId)
                                .stageTimings(createStageTimingsForDoctoral(2024))
                                .build()))
                        .build(),

                Cohort.builder()
                        .name("2025-2029")
                        .intakeYear(2025)
                        .graduationYear(2029)
                        .batch(3)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(ProgramVersionInfo.builder()
                                .programVersionId(doctoralId)
                                .stageTimings(createStageTimingsForDoctoral(2025))
                                .build()))
                        .build(),

                Cohort.builder()
                        .name("2026-2030")
                        .intakeYear(2026)
                        .graduationYear(2030)
                        .batch(4)
                        .status(CohortStatus.IN_PROGRESS)
                        .programVersionInfo(List.of(ProgramVersionInfo.builder()
                                .programVersionId(doctoralId)
                                .stageTimings(createStageTimingsForDoctoral(2026))
                                .build()))
                        .build()
        );

        cohortRepository.saveAll(cohorts);
        log.info("Created {} cohorts successfully", cohorts.size());
    }

    private String getProgramVersionId(DegreeLevel degreeLevel, MasterTrack track) {
        log.info("Looking up active ProgramVersion for degreeLevel={}, track={}", degreeLevel, track);

        Optional<ProgramVersion> optionalVersion = (track == null)
                ? programVersionRepository.findFirstByActiveTrueAndDegreeLevelAndTrackIsNullOrderByCreatedAtDesc(degreeLevel)
                : programVersionRepository.findFirstByActiveTrueAndDegreeLevelAndTrackOrderByCreatedAtDesc(degreeLevel, track);

        return optionalVersion
                .map(ProgramVersion::getId)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Không tìm thấy ProgramVersion hoạt động cho %s, %s", degreeLevel, track)));
    }


    private Map<String, StageTiming> createStageTimingsForMasterResearch(int intakeYear) {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        timings.put(StageKey.INSTRUCTOR_REGISTRATION.name(),
                new StageTiming("Đăng ký người hướng dẫn",
                        LocalDate.of(intakeYear + 1, 3, 1), LocalDate.of(intakeYear + 1, 3, 15),
                        ""));
        timings.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageTiming("Đăng ký đề tài",
                        LocalDate.of(intakeYear + 1, 3, 16), LocalDate.of(intakeYear + 1, 4, 15),
                        ""));
        timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageTiming("Nộp đề cương luận văn",
                        LocalDate.of(intakeYear + 1, 4, 16), LocalDate.of(intakeYear + 1, 5, 15),
                        ""));
        timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageTiming("Xét duyệt đề cương",
                        LocalDate.of(intakeYear + 1, 5, 16), LocalDate.of(intakeYear + 1, 6, 5),
                        ""));
        timings.put(StageKey.THESIS_EXECUTION.name(),
                new StageTiming("Thực hiện đề tài (6 tháng)",
                        LocalDate.of(intakeYear + 1, 6, 6), LocalDate.of(intakeYear + 1, 12, 5),
                        ""));
        timings.put(StageKey.EXTENSION.name(),
                new StageTiming("Gia hạn",
                        LocalDate.of(intakeYear + 1, 11, 15), LocalDate.of(intakeYear + 1, 11, 30),
                        ""));
        timings.put(StageKey.THESIS_SUBMISSION.name(),
                new StageTiming("Nộp luận văn",
                        LocalDate.of(intakeYear + 1, 12, 6), LocalDate.of(intakeYear + 1, 12, 15),
                        ""));
        timings.put(StageKey.DEFENSE.name(),
                new StageTiming("Bảo vệ luận văn",
                        LocalDate.of(intakeYear + 1, 12, 16), LocalDate.of(intakeYear + 1, 12, 31),
                        ""));
        timings.put(StageKey.FINAL_APPROVAL.name(),
                new StageTiming("Lưu kết quả bảo vệ",
                        LocalDate.of(intakeYear + 2, 1, 1), LocalDate.of(intakeYear + 2, 1, 5),
                        ""));
        return timings;
    }

    private Map<String, StageTiming> createStageTimingsForMasterApplication(int intakeYear) {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        
        if (intakeYear == 2025) {
            timings.put(StageKey.INSTRUCTOR_REGISTRATION.name(),
                    new StageTiming("Đăng ký người hướng dẫn",
                            LocalDate.of(2025, 4, 10), LocalDate.of(2025, 4, 25),
                            ""));
            timings.put(StageKey.TOPIC_REGISTRATION.name(),
                    new StageTiming("Đăng ký đề tài",
                            LocalDate.of(2025, 4, 26), LocalDate.of(2025, 5, 25),
                            ""));
            timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                    new StageTiming("Nộp đề cương luận văn",
                            LocalDate.of(2025, 5, 26), LocalDate.of(2025, 6, 25),
                            ""));
            timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                    new StageTiming("Xét duyệt đề cương",
                            LocalDate.of(2025, 6, 26), LocalDate.of(2025, 7, 15),
                            ""));
            timings.put(StageKey.THESIS_EXECUTION.name(),
                    new StageTiming("Thực hiện nghiên cứu (3 tháng)",
                            LocalDate.of(2025, 7, 16), LocalDate.of(2025, 10, 15),
                            ""));
            timings.put(StageKey.EXTENSION.name(),
                    new StageTiming("Gia hạn",
                            LocalDate.of(2025, 9, 15), LocalDate.of(2025, 9, 30),
                            ""));
            timings.put(StageKey.THESIS_SUBMISSION.name(),
                    new StageTiming("Nộp luận văn",
                            LocalDate.of(2025, 10, 16), LocalDate.of(2025, 10, 25),
                            ""));
            timings.put(StageKey.DEFENSE.name(),
                    new StageTiming("Bảo vệ luận văn",
                            LocalDate.of(2025, 10, 26), LocalDate.of(2025, 11, 10),
                            ""));
            timings.put(StageKey.FINAL_APPROVAL.name(),
                    new StageTiming("Lưu kết quả bảo vệ",
                            LocalDate.of(2025, 11, 11), LocalDate.of(2025, 11, 15),
                            ""));
        } else {
            timings.put(StageKey.INSTRUCTOR_REGISTRATION.name(),
                    new StageTiming("Đăng ký người hướng dẫn",
                            LocalDate.of(intakeYear + 1, 3, 1), LocalDate.of(intakeYear + 1, 3, 15),
                            ""));
            timings.put(StageKey.TOPIC_REGISTRATION.name(),
                    new StageTiming("Đăng ký đề tài",
                            LocalDate.of(intakeYear + 1, 3, 16), LocalDate.of(intakeYear + 1, 4, 15),
                            ""));
            timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                    new StageTiming("Nộp đề cương luận văn",
                            LocalDate.of(intakeYear + 1, 4, 16), LocalDate.of(intakeYear + 1, 5, 15),
                            ""));
            timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                    new StageTiming("Xét duyệt đề cương",
                            LocalDate.of(intakeYear + 1, 5, 16), LocalDate.of(intakeYear + 1, 6, 5),
                            ""));
            timings.put(StageKey.THESIS_EXECUTION.name(),
                    new StageTiming("Thực hiện nghiên cứu (3 tháng)",
                            LocalDate.of(intakeYear + 1, 6, 6), LocalDate.of(intakeYear + 1, 9, 5),
                            ""));
            timings.put(StageKey.EXTENSION.name(),
                    new StageTiming("Gia hạn",
                            LocalDate.of(intakeYear + 1, 8, 15), LocalDate.of(intakeYear + 1, 8, 31),
                            ""));
            timings.put(StageKey.THESIS_SUBMISSION.name(),
                    new StageTiming("Nộp luận văn",
                            LocalDate.of(intakeYear + 1, 9, 6), LocalDate.of(intakeYear + 1, 9, 15),
                            ""));
            timings.put(StageKey.DEFENSE.name(),
                    new StageTiming("Bảo vệ luận văn",
                            LocalDate.of(intakeYear + 1, 9, 16), LocalDate.of(intakeYear + 1, 9, 30),
                            ""));
            timings.put(StageKey.FINAL_APPROVAL.name(),
                    new StageTiming("Lưu kết quả bảo vệ",
                            LocalDate.of(intakeYear + 1, 10, 1), LocalDate.of(intakeYear + 1, 10, 5),
                            ""));
        }
        return timings;
    }

    private Map<String, StageTiming> createStageTimingsForDoctoral(int intakeYear) {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        timings.put(StageKey.INSTRUCTOR_REGISTRATION.name(),
                new StageTiming("Đăng ký GV hướng dẫn",
                        LocalDate.of(intakeYear + 2, 6, 1), LocalDate.of(intakeYear + 2, 6, 30),
                        ""));
        timings.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageTiming("Đăng ký đề tài nghiên cứu",
                        LocalDate.of(intakeYear + 2, 7, 1), LocalDate.of(intakeYear + 2, 7, 31),
                        ""));
        timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageTiming("Nộp đề cương luận án",
                        LocalDate.of(intakeYear + 2, 8, 1), LocalDate.of(intakeYear + 2, 8, 31),
                        ""));
        timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageTiming("Xét duyệt đề cương luận án",
                        LocalDate.of(intakeYear + 2, 9, 1), LocalDate.of(intakeYear + 2, 9, 30),
                        ""));
        timings.put(StageKey.RESEARCH_PLAN_SUBMISSION.name(),
                new StageTiming("Nộp kế hoạch nghiên cứu toàn khóa",
                        LocalDate.of(intakeYear + 2, 10, 1), LocalDate.of(intakeYear + 2, 10, 31),
                        ""));
        timings.put(StageKey.RESEARCH_PLAN_APPROVAL.name(),
                new StageTiming("Phê duyệt kế hoạch nghiên cứu",
                        LocalDate.of(intakeYear + 2, 11, 1), LocalDate.of(intakeYear + 2, 11, 30),
                        ""));
        timings.put(StageKey.DISSERTATION_COMPONENT_REVIEW.name(),
                new StageTiming("Đánh giá tiểu luận & chuyên đề",
                        LocalDate.of(intakeYear + 3, 12, 1), LocalDate.of(intakeYear + 3, 12, 31),
                        ""));
        timings.put(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL.name(),
                new StageTiming("Đánh giá luận án cấp Khoa",
                        LocalDate.of(intakeYear + 5, 3, 1), LocalDate.of(intakeYear + 5, 3, 31),
                        ""));
        timings.put(StageKey.EXTERNAL_REVIEW.name(),
                new StageTiming("Phản biện độc lập ngoài trường",
                        LocalDate.of(intakeYear + 5, 4, 1), LocalDate.of(intakeYear + 5, 5, 15),
                        ""));
        timings.put(StageKey.THESIS_SUBMISSION.name(),
                new StageTiming("Nộp luận án hoàn chỉnh",
                        LocalDate.of(intakeYear + 5, 5, 16), LocalDate.of(intakeYear + 5, 5, 31),
                        ""));
        timings.put(StageKey.SCHOOL_LEVEL_DEFENSE.name(),
                new StageTiming("Bảo vệ luận án cấp Trường",
                        LocalDate.of(intakeYear + 5, 6, 1), LocalDate.of(intakeYear + 5, 6, 15),
                        ""));
        timings.put(StageKey.FINAL_APPROVAL.name(),
                new StageTiming("Phê duyệt học vị Tiến sĩ",
                        LocalDate.of(intakeYear + 5, 6, 16), LocalDate.of(intakeYear + 5, 6, 30),
                        ""));
        return timings;
    }

}