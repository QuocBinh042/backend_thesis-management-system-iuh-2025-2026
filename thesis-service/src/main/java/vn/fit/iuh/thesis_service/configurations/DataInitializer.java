package vn.fit.iuh.thesis_service.configurations;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DataInitializer.java
 * @date 2025-06-04
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.*;
import vn.fit.iuh.thesis_service.repositories.ProgramConfigVersionRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final ProgramRepository programRepository;
    private final ProgramConfigVersionRepository programConfigVersionRepository;

    @PostConstruct
    public void init() {
        if (programRepository.count() > 0) {
            log.info("Programs collection already exists with data");
            return;
        }

        // --------- MilestoneConfig Master Research ---------
        MilestoneConfig milestoneMasterResearch = new MilestoneConfig();
        milestoneMasterResearch.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2025-01-01", "2025-01-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2025-01-16", "2025-01-31", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận văn", "2025-02-01", "2025-02-28", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.PROPOSAL_DEFENSE, createStageConfig(
                "Xét duyệt đề cương", "2025-03-01", "2025-03-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện nghiên cứu (6 tháng)", "2025-03-16", "2025-09-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.EXTENSION, createStageConfig(
                "Gia hạn", "2025-08-01", "2025-08-15", false, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận văn", "2025-09-16", "2025-09-30", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận văn", "2025-10-01", "2025-10-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterResearch.getStageConfigs().put(StageKey.RESULT_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2025-10-16", "2025-10-20", true, List.of(DegreeLevel.MASTER)));

        // --------- MilestoneConfig Master Application ---------
        MilestoneConfig milestoneMasterApplication = new MilestoneConfig();
        milestoneMasterApplication.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2025-01-01", "2025-01-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2025-01-16", "2025-01-31", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận văn", "2025-02-01", "2025-02-15", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.PROPOSAL_DEFENSE, createStageConfig(
                "Xét duyệt đề cương", "2025-02-16", "2025-02-28", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện đề tài ứng dụng (3 tháng)", "2025-03-01", "2025-05-31", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.EXTENSION, createStageConfig(
                "Gia hạn", "2025-05-01", "2025-05-15", false, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận văn", "2025-06-01", "2025-06-10", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận văn", "2025-06-11", "2025-06-20", true, List.of(DegreeLevel.MASTER)));
        milestoneMasterApplication.getStageConfigs().put(StageKey.RESULT_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2025-06-21", "2025-06-25", true, List.of(DegreeLevel.MASTER)));

        // --------- MilestoneConfig Doctoral ---------
        MilestoneConfig milestoneDoctoral = new MilestoneConfig();
        milestoneDoctoral.getStageConfigs().put(StageKey.SUPERVISOR_REGISTRATION, createStageConfig(
                "Đăng ký người hướng dẫn", "2025-01-01", "2025-02-01", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.TOPIC_REGISTRATION, createStageConfig(
                "Đăng ký đề tài", "2025-02-02", "2025-03-01", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.PROPOSAL_SUBMISSION, createStageConfig(
                "Nộp đề cương luận án", "2025-03-02", "2025-04-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.PROPOSAL_DEFENSE, createStageConfig(
                "Xét duyệt đề cương", "2025-04-16", "2025-05-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.RESEARCH_PLAN_SUBMISSION, createStageConfig(
                "Nộp kế hoạch nghiên cứu toàn khóa", "2025-05-16", "2025-06-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.RESEARCH_PLAN_APPROVAL, createStageConfig(
                "Phê duyệt kế hoạch nghiên cứu", "2025-06-16", "2025-07-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.THESIS_EXECUTION, createStageConfig(
                "Thực hiện nghiên cứu", "2025-07-16", "2026-06-30", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.PROGRESS_REPORT1, createStageConfig(
                "Báo cáo tiến độ lần 1", "2025-10-01", "2025-10-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.PROGRESS_REPORT2, createStageConfig(
                "Báo cáo tiến độ lần 2", "2026-03-01", "2026-03-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.EXTERNAL_REVIEW, createStageConfig(
                "Phản biện độc lập", "2026-06-01", "2026-06-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.THESIS_SUBMISSION, createStageConfig(
                "Nộp luận án", "2026-06-16", "2026-07-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.DEFENSE, createStageConfig(
                "Bảo vệ luận án", "2026-07-16", "2026-07-31", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.SCHOOL_LEVEL_DEFENSE, createStageConfig(
                "Bảo vệ luận án cấp Trường", "2026-08-01", "2026-08-15", true, List.of(DegreeLevel.DOCTORAL)));
        milestoneDoctoral.getStageConfigs().put(StageKey.RESULT_APPROVAL, createStageConfig(
                "Lưu kết quả bảo vệ", "2026-08-16", "2026-08-31", true, List.of(DegreeLevel.DOCTORAL)));

        // --------- CommitteeRulesByStage ---------
        CommitteeRulesByStage committeeRulesByStage = new CommitteeRulesByStage();

        committeeRulesByStage.getRulesByStage().put(StageKey.PROPOSAL_DEFENSE, createCommitteeRule(
                5, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, false, List.of(AcademicDegree.PGS, AcademicDegree.GS)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 3, true, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 2, true, null)
                ),
                "Đề cương Tiến sĩ: 5-7 thành viên, CHAIR phải là PGS/GS, ít nhất 1 reviewer ngoài trường"
        ));

        committeeRulesByStage.getRulesByStage().put(StageKey.DEFENSE, createCommitteeRule(
                7, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, false, List.of(AcademicDegree.PGS, AcademicDegree.GS)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 3, 3, true, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 2, true, null)
                ),
                "Bảo vệ luận án: 7 thành viên, CHAIR phải là PGS/GS, có external reviewer"
        ));

        committeeRulesByStage.getRulesByStage().put(StageKey.SCHOOL_LEVEL_DEFENSE, createCommitteeRule(
                7, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, false, List.of(AcademicDegree.PGS, AcademicDegree.GS)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 3, 3, true, List.of(AcademicDegree.TS)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 2, true, null)
                ),
                "Bảo vệ luận án cấp Trường: 7 thành viên, CHAIR phải là PGS/GS, có external reviewer"
        ));

        committeeRulesByStage.getRulesByStage().put(StageKey.PROGRESS_REPORT1, createCommitteeRule(
                3, 3, false,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 0, 0, false, null)
                ),
                "Đánh giá chuyên đề 1: 3 thành viên, không cần external"
        ));

        committeeRulesByStage.getRulesByStage().put(StageKey.PROGRESS_REPORT2, createCommitteeRule(
                3, 3, false,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 1, 1, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 0, 0, false, null)
                ),
                "Đánh giá chuyên đề 2: 3 thành viên, không cần external"
        ));

        // --------- ProgramConfigVersions ---------
        ProgramConfigVersion verMasterResearch = new ProgramConfigVersion();
        verMasterResearch.setId("ver-master-research-01");
        verMasterResearch.setProgramId("prog-master-research");
        verMasterResearch.setVersion("V1");
        verMasterResearch.setSemester("2025-SPRING");
        verMasterResearch.setTrack(MasterTrack.RESEARCH);
        verMasterResearch.setMilestoneConfig(milestoneMasterResearch);
        verMasterResearch.setCommitteeRulesByStage(committeeRulesByStage);
        verMasterResearch.setCreatedAt(Instant.parse("2024-10-01T08:00:00Z"));

        ProgramConfigVersion verMasterApplication = new ProgramConfigVersion();
        verMasterApplication.setId("ver-master-application-01");
        verMasterApplication.setProgramId("prog-master-application");
        verMasterApplication.setVersion("V1");
        verMasterApplication.setSemester("2025-SPRING");
        verMasterApplication.setTrack(MasterTrack.APPLICATION);
        verMasterApplication.setMilestoneConfig(milestoneMasterApplication);
        verMasterApplication.setCommitteeRulesByStage(committeeRulesByStage);
        verMasterApplication.setCreatedAt(Instant.parse("2024-10-01T08:00:00Z"));

        ProgramConfigVersion verDoctoral = new ProgramConfigVersion();
        verDoctoral.setId("ver-doctoral-01");
        verDoctoral.setProgramId("prog-doctoral");
        verDoctoral.setVersion("V1");
        verDoctoral.setSemester("2025-SPRING");
        verDoctoral.setTrack(null);
        verDoctoral.setMilestoneConfig(milestoneDoctoral);
        verDoctoral.setCommitteeRulesByStage(committeeRulesByStage);
        verDoctoral.setCreatedAt(Instant.parse("2024-10-01T08:00:00Z"));

        programConfigVersionRepository.saveAll(List.of(verMasterResearch, verMasterApplication, verDoctoral));

        // --------- Programs ---------
        Program progMasterResearch = new Program();
        progMasterResearch.setId("prog-master-research");
        progMasterResearch.setDegreeLevel(DegreeLevel.MASTER);
        progMasterResearch.setStrategy(null);
        progMasterResearch.setCurrentVersion(verMasterResearch);
        progMasterResearch.setVersions(List.of(verMasterResearch));

        Program progMasterApplication = new Program();
        progMasterApplication.setId("prog-master-application");
        progMasterApplication.setDegreeLevel(DegreeLevel.MASTER);
        progMasterApplication.setStrategy(null);
        progMasterApplication.setCurrentVersion(verMasterApplication);
        progMasterApplication.setVersions(List.of(verMasterApplication));

        Program progDoctoral = new Program();
        progDoctoral.setId("prog-doctoral");
        progDoctoral.setDegreeLevel(DegreeLevel.DOCTORAL);
        progDoctoral.setStrategy(null);
        progDoctoral.setCurrentVersion(verDoctoral);
        progDoctoral.setVersions(List.of(verDoctoral));

        programRepository.saveAll(List.of(progMasterResearch, progMasterApplication, progDoctoral));

        log.info("Sample Programs and configurations inserted successfully");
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

    private CommitteeRules createCommitteeRule(
            int minMembers,
            int maxMembers,
            boolean externalRequiredOverall,
            Map<CommitteeRole, CommitteeRoleRule> rolesPattern,
            String note
    ) {
        CommitteeRules rule = new CommitteeRules();
        rule.setMinMembers(minMembers);
        rule.setMaxMembers(maxMembers);
        rule.setExternalRequiredOverall(externalRequiredOverall);
        rule.setRolesPattern(rolesPattern);
        rule.setNote(note);
        return rule;
    }

    private Map<CommitteeRole, CommitteeRoleRule> createRolesPatternMap(CommitteeRoleRuleData... datas) {
        Map<CommitteeRole, CommitteeRoleRule> map = new HashMap<>();
        for (CommitteeRoleRuleData data : datas) {
            CommitteeRoleRule rule = new CommitteeRoleRule();
            rule.setMinMembers(data.minMembers);
            rule.setMaxMembers(data.maxMembers);
            rule.setExternalAllowed(data.externalAllowed);
            rule.setRequiredDegrees(data.requiredDegrees);
            map.put(data.role, rule);
        }
        return map;
    }

    private static class CommitteeRoleRuleData {
        CommitteeRole role;
        int minMembers;
        int maxMembers;
        boolean externalAllowed;
        List<AcademicDegree> requiredDegrees;

        CommitteeRoleRuleData(CommitteeRole role, int minMembers, int maxMembers, boolean externalAllowed, List<AcademicDegree> requiredDegrees) {
            this.role = role;
            this.minMembers = minMembers;
            this.maxMembers = maxMembers;
            this.externalAllowed = externalAllowed;
            this.requiredDegrees = requiredDegrees;
        }
    }
}
