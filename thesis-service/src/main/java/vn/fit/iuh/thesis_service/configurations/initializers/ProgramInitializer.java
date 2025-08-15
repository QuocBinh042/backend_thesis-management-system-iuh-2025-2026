package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.domain.academic.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorAssignmentRule;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorConstraint;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramInitializer.java
 * @date 6/8/2025 2:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class ProgramInitializer {

    private final ProgramRepository programRepository;
    private final ProgramVersionRepository programVersionRepository;

    public void initPrograms() {
        List<Program> programs = List.of(
                Program.builder()
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.RESEARCH)
                        .name("Thạc sĩ - Nghiên cứu")
                        .description("Chương trình Thạc sĩ hướng Nghiên cứu")
                        .build(),
                Program.builder()
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.APPLICATION)
                        .name("Thạc sĩ - Ứng dụng")
                        .description("Chương trình Thạc sĩ hướng Ứng dụng")
                        .build(),
                Program.builder()
                        .degreeLevel(DegreeLevel.DOCTORAL)
                        .name("Tiến sĩ")
                        .description("Chương trình Tiến sĩ")
                        .build()
        );
        programRepository.saveAll(programs);
    }

    public void initProgramVersions(
            Map<MasterTrack, CommitteeRulesByStage> committeeRulesMap,
            SupervisorConstraint supConMaster,
            SupervisorConstraint supConDoctoral,
            ReviewPolicy reviewPolicyMasterResearch,
            ReviewPolicy reviewPolicyMasterApplication,
            ReviewPolicy reviewPolicyDoctoral
    ) {
        // Khởi tạo rule cho từng loại chương trình
        SupervisorAssignmentRule ruleMasterResearch = new SupervisorAssignmentRule();
        ruleMasterResearch.setMaxSupervisorsPerStudent(2);
        ruleMasterResearch.setMinInternalSupervisors(1);
        ruleMasterResearch.setMaxInternalSupervisors(1);
        ruleMasterResearch.setAllowExternalSupervisors(true);

        SupervisorAssignmentRule ruleMasterApplication = new SupervisorAssignmentRule();
        ruleMasterApplication.setMaxSupervisorsPerStudent(2);
        ruleMasterApplication.setMinInternalSupervisors(1);
        ruleMasterApplication.setMaxInternalSupervisors(1);
        ruleMasterApplication.setAllowExternalSupervisors(true);

        SupervisorAssignmentRule ruleDoctoral = new SupervisorAssignmentRule();
        ruleDoctoral.setMaxSupervisorsPerStudent(2);
        ruleDoctoral.setMinInternalSupervisors(1);
        ruleDoctoral.setMaxInternalSupervisors(2);
        ruleDoctoral.setAllowExternalSupervisors(true);

        String progMasterResearchId = programRepository
                .findByDegreeLevelAndTrack(DegreeLevel.MASTER, MasterTrack.RESEARCH)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy chương trình Master Research"))
                .getId();

        String progMasterApplicationId = programRepository
                .findByDegreeLevelAndTrack(DegreeLevel.MASTER, MasterTrack.APPLICATION)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy chương trình Master Application"))
                .getId();

        String progDoctoralId = programRepository
                .findByDegreeLevelAndTrack(DegreeLevel.DOCTORAL, null)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy chương trình Doctoral"))
                .getId();

        List<ProgramVersion> programVersions = List.of(
                ProgramVersion.builder()
                        .programId(progMasterResearchId)
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.RESEARCH)
                        .name("ThS Nghiên cứu – Ver 2025 (TT23/QĐ1052)")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRulesByStage(committeeRulesMap.get(MasterTrack.RESEARCH))
                        .supervisorConstraintId(supConMaster.getId())
                        .supervisorAssignmentRule(ruleMasterResearch)
                        .reviewPolicy(reviewPolicyMasterResearch)
                        .stageMeta(createStageMetaForMasterResearch())
                        .build(),

                ProgramVersion.builder()
                        .programId(progMasterApplicationId)
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.APPLICATION)
                        .name("ThS Ứng dụng – Ver 2025 (TT23/QĐ1052)")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRulesByStage(committeeRulesMap.get(MasterTrack.APPLICATION))
                        .supervisorConstraintId(supConMaster.getId())
                        .supervisorAssignmentRule(ruleMasterApplication)
                        .reviewPolicy(reviewPolicyMasterApplication)
                        .stageMeta(createStageMetaForMasterApplication())
                        .build(),

                ProgramVersion.builder()
                        .programId(progDoctoralId)
                        .degreeLevel(DegreeLevel.DOCTORAL)
                        .track(null)
                        .name("Tiến sĩ – Ver 2025 (TT18/QĐ1053)")
                        .regulationDocument("Thông tư 18/2021/TT-BGDĐT và Quyết định 1053/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRulesByStage(committeeRulesMap.get(null))
                        .supervisorConstraintId(supConDoctoral.getId())
                        .supervisorAssignmentRule(ruleDoctoral)
                        .reviewPolicy(reviewPolicyDoctoral)
                        .stageMeta(createStageMetaForDoctoral())
                        .build()
        );
        programVersionRepository.saveAll(programVersions);
    }

    private Map<String, StageMeta> createStageMetaForMasterResearch() {
        Map<String, StageMeta> meta = new LinkedHashMap<>();
        meta.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageMeta("Đăng ký người hướng dẫn", true, null, 14));
        meta.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageMeta("Đăng ký đề tài", true, null, 30));
        meta.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageMeta("Nộp đề cương luận văn", true, null, 30));
        meta.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageMeta("Xét duyệt đề cương", true, null, 20));
        meta.put(StageKey.THESIS_EXECUTION.name(),
                new StageMeta("Thực hiện đề tài (6 tháng)", true, null, 180));
        meta.put(StageKey.EXTENSION.name(),
                new StageMeta("Gia hạn", false, null, 15));
        meta.put(StageKey.THESIS_SUBMISSION.name(),
                new StageMeta("Nộp luận văn", true, null, 10));
        meta.put(StageKey.DEFENSE.name(),
                new StageMeta("Bảo vệ luận văn", true, null, 15));
        meta.put(StageKey.FINAL_APPROVAL.name(),
                new StageMeta("Lưu kết quả bảo vệ", true, null, 5));
        return meta;
    }

    private Map<String, StageMeta> createStageMetaForMasterApplication() {
        Map<String, StageMeta> meta = new LinkedHashMap<>();
        meta.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageMeta("Đăng ký người hướng dẫn", true, null, 14));
        meta.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageMeta("Đăng ký đề tài", true, null, 30));
        meta.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageMeta("Nộp đề cương luận văn", true, null, 30));
        meta.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageMeta("Xét duyệt đề cương", true, null, 20));
        meta.put(StageKey.THESIS_EXECUTION.name(),
                new StageMeta("Thực hiện nghiên cứu (3 tháng)", true, null, 90));
        meta.put(StageKey.EXTENSION.name(),
                new StageMeta("Gia hạn", false, null, 15));
        meta.put(StageKey.THESIS_SUBMISSION.name(),
                new StageMeta("Nộp luận văn", true, null, 10));
        meta.put(StageKey.DEFENSE.name(),
                new StageMeta("Bảo vệ luận văn", true, null, 15));
        meta.put(StageKey.FINAL_APPROVAL.name(),
                new StageMeta("Lưu kết quả bảo vệ", true, null, 5));
        return meta;
    }

    private Map<String, StageMeta> createStageMetaForDoctoral() {
        Map<String, StageMeta> meta = new LinkedHashMap<>();
        meta.put(StageKey.SUPERVISOR_REGISTRATION.name(),
                new StageMeta("Đăng ký Giảng viên hướng dẫn", true, null, 30));
        meta.put(StageKey.TOPIC_REGISTRATION.name(),
                new StageMeta("Đăng ký đề tài nghiên cứu", true, null, 31));
        meta.put(StageKey.PROPOSAL_SUBMISSION.name(),
                new StageMeta("Nộp đề cương luận án", true, null, 31));
        meta.put(StageKey.PROPOSAL_APPROVAL.name(),
                new StageMeta("Xét duyệt đề cương luận án", true, null, 30));
        meta.put(StageKey.RESEARCH_PLAN_SUBMISSION.name(),
                new StageMeta("Nộp kế hoạch nghiên cứu toàn khóa", true, null, 31));
        meta.put(StageKey.RESEARCH_PLAN_APPROVAL.name(),
                new StageMeta("Phê duyệt kế hoạch nghiên cứu", true, null, 30));
        meta.put(StageKey.DISSERTATION_COMPONENT_REVIEW.name(),
                new StageMeta("Đánh giá tiểu luận tổng quan và chuyên đề tiến sĩ", true, null, 31));
        meta.put(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL.name(),
                new StageMeta("Đánh giá luận án cấp đơn vị chuyên môn", true, null, 31));
        meta.put(StageKey.EXTERNAL_REVIEW.name(),
                new StageMeta("Phản biện độc lập ngoài trường", true, null, 45));
        meta.put(StageKey.THESIS_SUBMISSION.name(),
                new StageMeta("Nộp luận án hoàn chỉnh", true, null, 15));
        meta.put(StageKey.SCHOOL_LEVEL_DEFENSE.name(),
                new StageMeta("Bảo vệ luận án cấp Trường", true, null, 15));
        meta.put(StageKey.FINAL_APPROVAL.name(),
                new StageMeta("Phê duyệt công nhận học vị Tiến sĩ", true, null, 15));
        return meta;
    }

}
