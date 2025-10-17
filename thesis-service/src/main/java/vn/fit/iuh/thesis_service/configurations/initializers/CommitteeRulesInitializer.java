package vn.fit.iuh.thesis_service.configurations.initializers;

import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRoleRule;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;

import java.util.*;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRulesInitializer.java
 * @date 6/8/2025 2:58 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
public class CommitteeRulesInitializer {

    public List<CommitteeRules> initAllCommitteeRules() {
        List<CommitteeRules> allRules = new ArrayList<>();
        allRules.addAll(initMasterResearchRules());
        allRules.addAll(initMasterApplicationRules());
        allRules.addAll(initDoctoralRules());
        return allRules;
    }

    private List<CommitteeRules> initMasterResearchRules() {
        List<CommitteeRules> rules = new ArrayList<>();

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.PROPOSAL_APPROVAL)
                .minMemberCount(4)
                .maxMemberCount(5)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  1, false, false, null)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("ThS - Nghiên cứu: hội đồng xét duyệt đề cương cần 4-5 thành viên, không bắt buộc có người phản biện ngoài trường")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.DEFENSE)
                .minMemberCount(5)
                .maxMemberCount(5)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, true, false, List.of(AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,2, true, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  1, true, false, null)
                ))
                .label("Hội đồng bảo vệ đề tài")
                .note("ThS - Nghiên cứu:  hội đồng bảo vệ luận văn gồm 5 thành viên, phải có ít nhất 1 người phản biện ngoài trường")
                .build());

        return rules;
    }

    private List<CommitteeRules> initMasterApplicationRules() {
        List<CommitteeRules> rules = new ArrayList<>();

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.PROPOSAL_APPROVAL)
                .minMemberCount(3)
                .maxMemberCount(3)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, false, false, null)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("ThS - Ứng dụng: hội đồng xét duyệt đề cương gồm 3 thành viên, không bắt buộc có người ngoài trường")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.DEFENSE)
                .minMemberCount(3)
                .maxMemberCount(3)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false,
                                List.of(AcademicDegree.ASSOCIATE_PROFESSOR, AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, true, true, null)
                ))
                .label("Hội đồng bảo vệ đề tài")
                .note("ThS - Ứng dụng: hội đồng bảo vệ đồ án/ đề án/ luận văn gồm 3 thành viên, người phải biện phải ngoài trường")
                .build());

        return rules;
    }

    private List<CommitteeRules> initDoctoralRules() {
        List<CommitteeRules> rules = new ArrayList<>();

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.PROPOSAL_APPROVAL)
                .minMemberCount(5)
                .maxMemberCount(5)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, false, false, null)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("Hội đồng xét duyệt đề cương, 5 thành viên. linh hoạt thành phần")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.DISSERTATION_COMPONENT_REVIEW)
                .minMemberCount(5)
                .maxMemberCount(5)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, false, false, null)
                ))
                .label("Hội đồng đánh giá tiểu luận tổng quan, chuyên đề")
                .note("Hội đồng đánh giá tiểu luận tổng quan & chuyên đề. 5 thành viên, linh hoạt")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.DEFENSE)
                .minMemberCount(7)
                .maxMemberCount(7)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, List.of(AcademicDegree.PROFESSOR, AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, true, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, false, true, null)
                ))
                .label("Hội đồng đánh giá luận án cấp đơn vị chuyên môn")
                .note("Hội đồng LATS cấp đơn vị chuyên môn. Chủ tịch là GS/PGS trong trường, phản biện gồm 1 trong trường và không đồng tác giả")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.EXTERNAL_REVIEW)
                .minMemberCount(2)
                .maxMemberCount(2)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, true, true, null)
                ))
                .label("Hội đồng phản biện độc lập")
                .note("Phản biện độc lập. Thành viên PBĐL không được ngồi bất kỳ hội đồng LATS nào của NCS, không phải là người của cơ sở đào tạo. NHD và PBĐL không cùng cơ quan công tác")
                .build());

        rules.add(CommitteeRules.builder()
                .stageKey(StageKey.SCHOOL_LEVEL_DEFENSE)
                .minMemberCount(7)
                .maxMemberCount(7)
                .roles(createRolesList(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, false, false, List.of(AcademicDegree.PROFESSOR, AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, true, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, false, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  0, false, true, null)
                ))
                .label("Hội đồng đánh giá luận án cấp trường")
                .note("Hội đồng LATS cấp trường. Chủ tịch GS/PGS, ít nhất 2 thành viên ngoài trường, không quá 2 người chưa có học hàm GS/PGS, không trùng quá 3 người với cấp dưới")
                .build());

        return rules;
    }

    private List<CommitteeRoleRule> createRolesList(CommitteeRoleRuleData... datas) {
        List<CommitteeRoleRule> list = new ArrayList<>();
        for (CommitteeRoleRuleData data : datas) {
            list.add(CommitteeRoleRule.builder()
                    .role(data.role)
                    .memberCount(data.memberCount)
                    .externalAllowed(data.externalAllowed)
                    .externalRequired(data.externalRequired)
                    .requiredDegrees(data.requiredDegrees)
                    .build());
        }
        return list;
    }

    private static class CommitteeRoleRuleData {
        public final CommitteeRole role;
        public final int memberCount;
        public final boolean externalRequired;
        public final boolean externalAllowed;
        public final List<AcademicDegree> requiredDegrees;

        public CommitteeRoleRuleData(CommitteeRole role,
                                     int memberCount,
                                     boolean externalRequired,
                                     boolean externalAllowed,
                                     List<AcademicDegree> requiredDegrees) {
            this.role = role;
            this.memberCount = memberCount;
            this.externalRequired = externalRequired;
            this.externalAllowed = externalAllowed;
            this.requiredDegrees = requiredDegrees;     
        }
    }
}