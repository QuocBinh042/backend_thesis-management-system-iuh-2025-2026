package vn.fit.iuh.thesis_service.configurations.initializers;

import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRoleRule;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRules;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRulesByStage;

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

    public CommitteeRulesByStage initCommitteeRules() {
        CommitteeRulesByStage committeeRulesByStage = new CommitteeRulesByStage();

        // Quy tắc cho giai đoạn đề cương (Proposal Defense)
        committeeRulesByStage.getRulesByStage().put(StageKey.PROPOSAL_APPROVAL, createCommitteeRule(
                5, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, true,
                                List.of(AcademicDegree.ASSOCIATE_PROFESSOR, AcademicDegree.PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false,
                                List.of(AcademicDegree.DOCTOR, AcademicDegree.DOCTOR_OF_SCIENCE)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 3, true,
                                List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 2, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.OTHER, 0, 1, false, null)
                ),
                "Đề cương luận văn: 5-7 thành viên, CHAIR phải là PGS/GS, ít nhất 1 reviewer ngoài trường"
        ));

        // Quy tắc cho giai đoạn bảo vệ luận văn (Final Defense)
        committeeRulesByStage.getRulesByStage().put(StageKey.DEFENSE, createCommitteeRule(
                7, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, true,
                                List.of(AcademicDegree.ASSOCIATE_PROFESSOR, AcademicDegree.PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false,
                                List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 3, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 3, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.OTHER, 0, 2, false, null)
                ),
                "Bảo vệ luận văn: 7 thành viên, CHAIR phải là PGS/GS, 2 reviewer ngoài trường"
        ));

        // Quy tắc cho giai đoạn phê duyệt kế hoạch nghiên cứu (Tiến sĩ)
        committeeRulesByStage.getRulesByStage().put(StageKey.RESEARCH_PLAN_APPROVAL, createCommitteeRule(
                5, 7, true,
                createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR, 1, 1, true,
                                List.of(AcademicDegree.PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY, 1, 1, false,
                                List.of(AcademicDegree.DOCTOR_OF_SCIENCE)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 3, true,
                                List.of(AcademicDegree.DOCTOR_OF_SCIENCE)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER, 1, 2, true,
                                List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.OTHER, 0, 1, false, null)
                ),
                "Phê duyệt kế hoạch nghiên cứu Tiến sĩ: 5-7 thành viên, CHAIR phải là GS, ít nhất 2 TSKH"
        ));

        return committeeRulesByStage;
    }

    private CommitteeRules createCommitteeRule(int minMembers, int maxMembers, boolean externalAllowed,
                                               Map<CommitteeRole, CommitteeRoleRule> rolesPatternMap, String note) {
        CommitteeRules committeeRule = new CommitteeRules();
        committeeRule.setMinMembers(minMembers);
        committeeRule.setMaxMembers(maxMembers);
        committeeRule.setExternalRequiredOverall(externalAllowed);
        committeeRule.setRolesPattern(rolesPatternMap);
        committeeRule.setNote(note);
        return committeeRule;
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
        public CommitteeRole role;
        public int minMembers;
        public int maxMembers;
        public boolean externalAllowed;
        public List<AcademicDegree> requiredDegrees;

        CommitteeRoleRuleData(CommitteeRole role, int minMembers, int maxMembers, boolean externalAllowed, List<AcademicDegree> requiredDegrees) {
            this.role = role;
            this.minMembers = minMembers;
            this.maxMembers = maxMembers;
            this.externalAllowed = externalAllowed;
            this.requiredDegrees = requiredDegrees;
        }
    }
}