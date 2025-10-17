package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.InstructorAssignmentRule;
import vn.fit.iuh.thesis_service.domain.academic.GuidanceValue;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.repositories.academic.InstructorConstraintRepository;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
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

    private final ProgramVersionRepository programVersionRepository;
    private final InstructorConstraintRepository instructorConstraintRepository;
    private final InstructorConstraintInitializer instructorConstraintInitializer;
    private final ReviewPolicyInitializer reviewPolicyInitializer;
    private final CommitteeRulesInitializer committeeRulesInitializer;
    public void initProgramVersions() {
        var committeeRules = committeeRulesInitializer.initAllCommitteeRules();
        
        var reviewPolicyMasterResearch = reviewPolicyInitializer.initMasterResearchReviewPolicy();
        var reviewPolicyMasterApplication = reviewPolicyInitializer.initMasterApplicationReviewPolicy();
        var reviewPolicyDoctoral = reviewPolicyInitializer.initDoctoralReviewPolicy();
        
        var instructorConstraintMaster = instructorConstraintInitializer.initMasterInstructorConstraint();
        var instructorConstraintDoctoral = instructorConstraintInitializer.initDoctoralInstructorConstraint();
        
        if (instructorConstraintRepository.count() == 0) {
            instructorConstraintMaster = instructorConstraintRepository.save(instructorConstraintMaster);
            instructorConstraintDoctoral = instructorConstraintRepository.save(instructorConstraintDoctoral);
        } else {
            instructorConstraintMaster = instructorConstraintRepository.findAll().stream().findFirst().orElse(instructorConstraintMaster);
            instructorConstraintDoctoral = instructorConstraintRepository.findAll().stream().skip(1).findFirst().orElse(instructorConstraintDoctoral);
        }
        InstructorAssignmentRule ruleMasterResearch = new InstructorAssignmentRule();
        ruleMasterResearch.setMaxCount(2);
        ruleMasterResearch.setInternalCount(1);
        ruleMasterResearch.setExternalCount(1);

        InstructorAssignmentRule ruleMasterApplication = new InstructorAssignmentRule();
        ruleMasterApplication.setMaxCount(2);
        ruleMasterApplication.setInternalCount(1);
        ruleMasterApplication.setExternalCount(1);

        InstructorAssignmentRule ruleDoctoral = new InstructorAssignmentRule();
        ruleDoctoral.setMaxCount(2);
        ruleDoctoral.setInternalCount(1);
        ruleDoctoral.setExternalCount(1);

        List<ProgramVersion> programVersions = List.of(
                ProgramVersion.builder()
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.RESEARCH)
                        .name("ThS Nghiên cứu – Ver 2025 (TT23/QĐ1052)")
                        .programName("Thạc sĩ Nghiên cứu")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRules(committeeRules)
                        .instructorConstraintId(instructorConstraintMaster.getId())
                        .instructorAssignmentRule(ruleMasterResearch)
                        .reviewPolicy(reviewPolicyMasterResearch)
                        .stageMeta(createStageMetaForMasterResearch())
                        .guidanceValues(createGuidanceValuesForMaster())
                        .build(),

                ProgramVersion.builder()
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.APPLICATION)
                        .name("ThS Ứng dụng – Ver 2025 (TT23/QĐ1052)")
                        .programName("Thạc sĩ Ứng dụng")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRules(committeeRules)
                        .instructorConstraintId(instructorConstraintMaster.getId())
                        .instructorAssignmentRule(ruleMasterApplication)
                        .reviewPolicy(reviewPolicyMasterApplication)
                        .stageMeta(createStageMetaForMasterApplication())
                        .guidanceValues(createGuidanceValuesForMaster())
                        .build(),

                ProgramVersion.builder()
                        .degreeLevel(DegreeLevel.DOCTORAL)
                        .track(null)
                        .name("Tiến sĩ – Ver 2025 (TT18/QĐ1053)")
                        .programName("Tiến sĩ")
                        .regulationDocument("Thông tư 18/2021/TT-BGDĐT và Quyết định 1053/QĐ-ĐHCN ngày 19/6/2023")
                        .active(true)
                        .committeeRules(committeeRules)
                        .instructorConstraintId(instructorConstraintDoctoral.getId())
                        .instructorAssignmentRule(ruleDoctoral)
                        .reviewPolicy(reviewPolicyDoctoral)
                        .stageMeta(createStageMetaForDoctoral())
                        .guidanceValues(createGuidanceValuesForDoctoral())
                        .build()
        );
        programVersionRepository.saveAll(programVersions);
    }

    private List<StageMeta> createStageMetaForMasterResearch() {
        return List.of(
                StageMeta.builder()
                        .stageKey(StageKey.INSTRUCTOR_REGISTRATION)
                        .label("Đăng ký người hướng dẫn")
                        .duration(14)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.TOPIC_REGISTRATION)
                        .label("Đăng ký đề tài")
                        .duration(30)           
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_SUBMISSION)
                        .label("Nộp đề cương luận văn")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_APPROVAL)
                        .label("Xét duyệt đề cương")
                        .duration(20)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.THESIS_EXECUTION)
                        .label("Thực hiện đề tài (6 tháng)")
                        .duration(180)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.THESIS_SUBMISSION)
                        .label("Nộp luận văn")
                        .duration(10)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.DEFENSE)
                        .label("Bảo vệ luận văn")
                        .duration(15)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.FINAL_APPROVAL)
                        .label("Lưu kết quả bảo vệ")
                        .duration(5)
                        .build()
        );
    }

    private List<StageMeta> createStageMetaForMasterApplication() {
        return List.of(
                StageMeta.builder()
                        .stageKey(StageKey.INSTRUCTOR_REGISTRATION)
                        .label("Đăng ký người hướng dẫn")
                        .duration(14)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.TOPIC_REGISTRATION)
                        .label("Đăng ký đề tài")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_SUBMISSION)
                        .label("Nộp đề cương luận văn")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_APPROVAL)
                        .label("Xét duyệt đề cương")
                        .duration(20)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.THESIS_EXECUTION)
                        .label("Thực hiện nghiên cứu (3 tháng)")
                        .duration(90)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.THESIS_SUBMISSION)
                        .label("Nộp luận văn")
                        .duration(10)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.DEFENSE)
                        .label("Bảo vệ luận văn")
                        .duration(15)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.FINAL_APPROVAL)
                        .label("Lưu kết quả bảo vệ")
                        .duration(5)
                        .build()
        );
    }

    private List<StageMeta> createStageMetaForDoctoral() {
        return List.of(
                StageMeta.builder()
                        .stageKey(StageKey.INSTRUCTOR_REGISTRATION)
                        .label("Đăng ký người hướng dẫn")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.TOPIC_REGISTRATION)
                        .label("Đăng ký đề tài")
                        .duration(31)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_SUBMISSION)
                        .label("Nộp đề cương luận án")
                        .duration(31)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.PROPOSAL_APPROVAL)
                        .label("Xét duyệt đề cương luận án")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.RESEARCH_PLAN_SUBMISSION)
                        .label("Nộp kế hoạch nghiên cứu toàn khóa")
                        .duration(31)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.RESEARCH_PLAN_APPROVAL)
                        .label("Phê duyệt kế hoạch nghiên cứu")
                        .duration(30)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.DISSERTATION_COMPONENT_REVIEW)
                        .label("Đánh giá tiểu luận tổng quan và chuyên đề tiến sĩ")
                        .duration(31)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.EVALUATION_AT_DEPARTMENT_LEVEL)
                        .label("Đánh giá luận án cấp đơn vị chuyên môn")
                        .duration(31)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.EXTERNAL_REVIEW)
                        .label("Phản biện độc lập ngoài trường")
                        .duration(45)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.THESIS_SUBMISSION)
                        .label("Nộp luận án hoàn chỉnh")
                        .duration(15)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.SCHOOL_LEVEL_DEFENSE)
                        .label("Bảo vệ luận án cấp Trường")
                        .duration(15)
                        .build(),
                StageMeta.builder()
                        .stageKey(StageKey.FINAL_APPROVAL)
                        .label("Phê duyệt công nhận học vị Tiến sĩ")
                        .duration(15)
                        .build()
        );
    }

    private Map<GuidanceModeValue, GuidanceValue> createGuidanceValuesForMaster() {
        Map<GuidanceModeValue, GuidanceValue> guidanceValues = new HashMap<>();
        
        guidanceValues.put(GuidanceModeValue.INTERNAL_INSTRUCTOR, 
            GuidanceValue.builder()
                .value(1.0)
                .label("Trong trường")
                .build());
        
        guidanceValues.put(GuidanceModeValue.EXTERNAL_INSTRUCTOR, 
            GuidanceValue.builder()
                .value(1.0)
                .label("Ngoài trường")
                .build());
        
        return guidanceValues;
    }

    private Map<GuidanceModeValue, GuidanceValue> createGuidanceValuesForDoctoral() {
        Map<GuidanceModeValue, GuidanceValue> guidanceValues = new HashMap<>();
        
        guidanceValues.put(GuidanceModeValue.INDEPENDENT, 
            GuidanceValue.builder()
                .value(1.0)
                .label("Hướng dẫn độc lập")
                .build());
        
        guidanceValues.put(GuidanceModeValue.CO_INSTRUCTOR, 
            GuidanceValue.builder()
                .value(0.5)
                .label("Đồng hướng dẫn")
                .build());
        
        guidanceValues.put(GuidanceModeValue.PRIMARY, 
            GuidanceValue.builder()
                .value(0.6)
                .label("Hướng dẫn chính")
                .build());
        
        guidanceValues.put(GuidanceModeValue.SECONDARY, 
            GuidanceValue.builder()
                .value(0.4)
                .label("Hướng dẫn phụ")
                .build());        
       
        return guidanceValues;
    }

}
