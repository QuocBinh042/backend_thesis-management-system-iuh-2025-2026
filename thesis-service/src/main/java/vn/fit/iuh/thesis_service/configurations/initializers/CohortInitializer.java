package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.domain.value.StageTiming;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;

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
                                        .stageTimings(createStageTimingsForMasterApplication())
                                        .build(),
                                ProgramEntry.builder()
                                        .programVersionId(masterResearchId)
                                        .stageTimings(createStageTimingsForMasterResearch())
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
                                        .stageTimings(createStageTimingsForDoctoral())
                                        .build()
                        ))
                        .build()
        );

        cohortRepository.saveAll(cohorts);
    }

    private String getProgramVersionId(DegreeLevel degreeLevel,
                                       MasterTrack track,
                                       String intakePeriod) {

        log.info("Looking up ProgramVersion for degreeLevel={}, track={}, intakePeriod={}",
                degreeLevel, track, intakePeriod);

        return programVersionRepository.findAll().stream()
                .peek(v -> log.debug("Checking: name={}, intakePeriod={}, level={}, track={}",
                        v.getName(), v.getIntakePeriod(), v.getDegreeLevel(), v.getTrack()))
                .filter(v -> degreeLevel == v.getDegreeLevel())
                .filter(v -> track == null ? v.getTrack() == null : track == v.getTrack())
                .filter(v -> intakePeriod.equals(v.getIntakePeriod()))
                .map(ProgramVersion::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Không tìm thấy ProgramVersion phù hợp cho %s, %s, %s",
                                degreeLevel, track, intakePeriod)));
    }

    private Map<String, StageTiming> createStageTimingsForMasterResearch() {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        timings.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageTiming("Đăng ký người hướng dẫn",
                        LocalDate.parse("2024-03-01"), LocalDate.parse("2024-03-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageTiming("Đăng ký đề tài",
                        LocalDate.parse("2024-03-16"), LocalDate.parse("2024-04-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageTiming("Nộp đề cương luận văn",
                        LocalDate.parse("2024-04-16"), LocalDate.parse("2024-05-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageTiming("Xét duyệt đề cương",
                        LocalDate.parse("2024-05-16"), LocalDate.parse("2024-06-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.THESIS_EXECUTION.name(),
                new StageTiming("Thực hiện đề tài (6 tháng)",
                        LocalDate.parse("2024-06-06"), LocalDate.parse("2024-12-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.EXTENSION.name(),
                new StageTiming("Gia hạn",
                        LocalDate.parse("2024-11-15"), LocalDate.parse("2024-11-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.THESIS_SUBMISSION.name(),
                new StageTiming("Nộp luận văn",
                        LocalDate.parse("2024-12-06"), LocalDate.parse("2024-12-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.DEFENSE.name(),
                new StageTiming("Bảo vệ luận văn",
                        LocalDate.parse("2024-12-16"), LocalDate.parse("2024-12-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.FINAL_APPROVAL.name(),
                new StageTiming("Lưu kết quả bảo vệ",
                        LocalDate.parse("2025-01-01"), LocalDate.parse("2025-01-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        return timings;
    }

    private Map<String, StageTiming> createStageTimingsForMasterApplication() {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        timings.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageTiming("Đăng ký người hướng dẫn",
                        LocalDate.parse("2024-03-01"), LocalDate.parse("2024-03-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageTiming("Đăng ký đề tài",
                        LocalDate.parse("2024-03-16"), LocalDate.parse("2024-04-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageTiming("Nộp đề cương luận văn",
                        LocalDate.parse("2024-04-16"), LocalDate.parse("2024-05-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageTiming("Xét duyệt đề cương",
                        LocalDate.parse("2024-05-16"), LocalDate.parse("2024-06-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.THESIS_EXECUTION.name(),
                new StageTiming("Thực hiện nghiên cứu (3 tháng)",
                        LocalDate.parse("2024-06-06"), LocalDate.parse("2024-09-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.EXTENSION.name(),
                new StageTiming("Gia hạn",
                        LocalDate.parse("2024-08-15"), LocalDate.parse("2024-08-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.THESIS_SUBMISSION.name(),
                new StageTiming("Nộp luận văn",
                        LocalDate.parse("2024-09-06"), LocalDate.parse("2024-09-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.DEFENSE.name(),
                new StageTiming("Bảo vệ luận văn",
                        LocalDate.parse("2024-09-16"), LocalDate.parse("2024-09-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.FINAL_APPROVAL.name(),
                new StageTiming("Lưu kết quả bảo vệ",
                        LocalDate.parse("2024-10-01"), LocalDate.parse("2024-10-05"),
                        MilestoneStatus.NOT_STARTED, ""));
        return timings;
    }

    private Map<String, StageTiming> createStageTimingsForDoctoral() {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        timings.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageTiming("Đăng ký GV hướng dẫn",
                        LocalDate.parse("2025-06-01"), LocalDate.parse("2025-06-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageTiming("Đăng ký đề tài nghiên cứu",
                        LocalDate.parse("2025-07-01"), LocalDate.parse("2025-07-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageTiming("Nộp đề cương luận án",
                        LocalDate.parse("2025-08-01"), LocalDate.parse("2025-08-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageTiming("Xét duyệt đề cương luận án",
                        LocalDate.parse("2025-09-01"), LocalDate.parse("2025-09-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.RESEARCH_PLAN_SUBMISSION.name(),
                new StageTiming("Nộp kế hoạch nghiên cứu toàn khóa",
                        LocalDate.parse("2025-10-01"), LocalDate.parse("2025-10-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.RESEARCH_PLAN_APPROVAL.name(),
                new StageTiming("Phê duyệt kế hoạch nghiên cứu",
                        LocalDate.parse("2025-11-01"), LocalDate.parse("2025-11-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.DISSERTATION_COMPONENT_REVIEW.name(),
                new StageTiming("Đánh giá tiểu luận & chuyên đề",
                        LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL.name(),
                new StageTiming("Đánh giá luận án cấp Khoa",
                        LocalDate.parse("2028-03-01"), LocalDate.parse("2028-03-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.EXTERNAL_REVIEW.name(),
                new StageTiming("Phản biện độc lập ngoài trường",
                        LocalDate.parse("2028-04-01"), LocalDate.parse("2028-05-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.THESIS_SUBMISSION.name(),
                new StageTiming("Nộp luận án hoàn chỉnh",
                        LocalDate.parse("2028-05-16"), LocalDate.parse("2028-05-31"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.SCHOOL_LEVEL_DEFENSE.name(),
                new StageTiming("Bảo vệ luận án cấp Trường",
                        LocalDate.parse("2028-06-01"), LocalDate.parse("2028-06-15"),
                        MilestoneStatus.NOT_STARTED, ""));
        timings.put(StageKey.FINAL_APPROVAL.name(),
                new StageTiming("Phê duyệt học vị Tiến sĩ",
                        LocalDate.parse("2028-06-16"), LocalDate.parse("2028-06-30"),
                        MilestoneStatus.NOT_STARTED, ""));
        return timings;
    }

}