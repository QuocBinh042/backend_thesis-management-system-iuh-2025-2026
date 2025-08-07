package vn.fit.iuh.thesis_service.configurations.initializers;

import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRoleRule;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRulesByStage;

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

    public Map<MasterTrack, CommitteeRulesByStage> initAllCommitteeRules() {
        Map<MasterTrack, CommitteeRulesByStage> rulesMap = new LinkedHashMap<>();
        rulesMap.put(MasterTrack.RESEARCH,    initMasterResearchRules());
        rulesMap.put(MasterTrack.APPLICATION, initMasterApplicationRules());
        rulesMap.put(null,           initDoctoralRules());
        return rulesMap;
    }

    private CommitteeRulesByStage initMasterResearchRules() {
        Map<StageKey, CommitteeRules> rules = new LinkedHashMap<>();

        // Thạc sĩ - Hướng nghiên cứu
        rules.put(StageKey.PROPOSAL_APPROVAL, CommitteeRules.builder()
                .minMembers(3)
                .maxMembers(5)
                .externalRequiredOverall(false)  // Không bắt buộc có người ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, 2, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  0, 1, false, false, null)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("ThS - Nghiên cứu: hội đồng xét duyệt đề cương cần 3–5 thành viên, không bắt buộc có người phản biện ngoài trường")
                .build());

        rules.put(StageKey.DEFENSE, CommitteeRules.builder()
                .minMembers(5)
                .maxMembers(5)
                .externalRequiredOverall(true)
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, true, false, List.of(AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,2, 2, true, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  1, 1, true, false, null)
                ))
                .label("Hội đồng bảo vệ đề tài")
                .note("ThS - Nghiên cứu:  hội đồng bảo vệ luận văn gồm 5 thành viên, phải có ít nhất 1 người phản biện ngoài trường")
                .build());

        return CommitteeRulesByStage.builder()
                .rulesByStage(rules)
                .build();
    }

    private CommitteeRulesByStage initMasterApplicationRules() {
        Map<StageKey, CommitteeRules> rules = new LinkedHashMap<>();

        // Thạc sĩ - Hướng ứng dụng
        rules.put(StageKey.PROPOSAL_APPROVAL, CommitteeRules.builder()
                .minMembers(3)
                .maxMembers(3)
                .externalRequiredOverall(false)
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, 1, false, false, null)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("ThS - Ứng dụng: hội đồng xét duyệt đề cương gồm 3 thành viên, không bắt buộc có người ngoài trường")
                .build());

        rules.put(StageKey.DEFENSE, CommitteeRules.builder()
                .minMembers(3)
                .maxMembers(3)
                .externalRequiredOverall(true)
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false,
                                List.of(AcademicDegree.ASSOCIATE_PROFESSOR, AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER,1, 1, true, true, null)
                ))
                .label("Hội đồng bảo vệ đề tài")
                .note("ThS - Ứng dụng: hội đồng bảo vệ đồ án/ đề án/ luận văn gồm 3 thành viên, người phải biện phải ngoài trường")
                .build());

        return CommitteeRulesByStage.builder()
                .rulesByStage(rules)
                .build();
    }


    private CommitteeRulesByStage initDoctoralRules() {
        Map<StageKey, CommitteeRules> rules = new LinkedHashMap<>();

        // 2. Hội đồng đánh giá đề cương chính thức
        rules.put(StageKey.PROPOSAL_APPROVAL, CommitteeRules.builder()
                .minMembers(5)
                .maxMembers(5)
                .externalRequiredOverall(false) // Không bắt buộc người ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, null),  // Chủ tịch
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, null),  // Thư ký
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, 3, false, false, null)   // Ủy viên (không phân biệt ngoài/trong)
                ))
                .label("Hội đồng xét duyệt đề cương")
                .note("Hội đồng xét duyệt đề cương, 5-7 thành viên. linh hoạt thành phần")
                .build());

        // 3. Hội đồng đánh giá tiểu luận tổng quan, chuyên đề
        rules.put(StageKey.DISSERTATION_COMPONENT_REVIEW, CommitteeRules.builder()
                .minMembers(5)
                .maxMembers(5)
                .externalRequiredOverall(false) // Không bắt buộc người ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, null),
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, 3, false, false, null)
                ))
                .label("Hội đồng đánh giá tiểu luận tổng quan, chuyên đề")
                .note("Hội đồng đánh giá tiểu luận tổng quan & chuyên đề. 5-7 thành viên, linh hoạt")
                .build());

        // 4. Hội đồng đánh giá luận án (LATS) cấp đơn vị chuyên môn
        rules.put(StageKey.DEFENSE, CommitteeRules.builder()
                .minMembers(7)
                .maxMembers(7)
                .externalRequiredOverall(true)  // Bắt buộc có người ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, List.of(AcademicDegree.PROFESSOR, AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 2, true, true, null), // 1 reviewer trong trường, 1 reviewer không đồng tác giả
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, 3, false, true, null),  // Ủy viên, có thể là người ngoài
                        new CommitteeRoleRuleData(CommitteeRole.OTHER,   0, 1, false, false, null)   // Vai trò khác nếu có
                ))
                .label("Hội đồng đánh giá luận án cấp đơn vị chuyên môn")
                .note("Hội đồng LATS cấp đơn vị chuyên môn. Chủ tịch là GS/PGS trong trường, phản biện gồm 1 trong trường và không đồng tác giả")
                .build());

        // 5. Phản biện độc lập
        rules.put(StageKey.EXTERNAL_REVIEW, CommitteeRules.builder()
                .minMembers(2)
                .maxMembers(2)
                .externalRequiredOverall(true) // Phải là người ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 2, true, true, null)
                ))
                .label("Hội đồng phản biện độc lập")
                .note("Phản biện độc lập. Thành viên PBĐL không được ngồi bất kỳ hội đồng LATS nào của NCS, không phải là người của cơ sở đào tạo. NHD và PBĐL không cùng cơ quan công tác")
                .build());

        // 6. Hội đồng đánh giá LATS cấp trường
        rules.put(StageKey.SCHOOL_LEVEL_DEFENSE, CommitteeRules.builder()
                .minMembers(7)
                .maxMembers(7)
                .externalRequiredOverall(true) // Ít nhất 2 thành viên ngoài trường
                .rolesPattern(createRolesPatternMap(
                        new CommitteeRoleRuleData(CommitteeRole.CHAIR,    1, 1, false, false, List.of(AcademicDegree.PROFESSOR, AcademicDegree.ASSOCIATE_PROFESSOR)),
                        new CommitteeRoleRuleData(CommitteeRole.SECRETARY,1, 1, false, false, List.of(AcademicDegree.DOCTOR)),
                        new CommitteeRoleRuleData(CommitteeRole.REVIEWER, 2, 2, true, true, null), // Phản biện đến từ trường khác
                        new CommitteeRoleRuleData(CommitteeRole.MEMBER,  3, 3, false, true, null),
                        new CommitteeRoleRuleData(CommitteeRole.OTHER,   0, 2, false, true, null)
                ))
                .label("Hội đồng đánh giá luận án cấp trường")
                .note("Hội đồng LATS cấp trường. Chủ tịch GS/PGS, ít nhất 2 thành viên ngoài trường, không quá 2 người chưa có học hàm GS/PGS, không trùng quá 3 người với cấp dưới")
                .build());

        return CommitteeRulesByStage.builder()
                .rulesByStage(rules)
                .build();
    }

    private Map<CommitteeRole, CommitteeRoleRule> createRolesPatternMap(CommitteeRoleRuleData... datas) {
        Map<CommitteeRole, CommitteeRoleRule> map = new HashMap<>();
        for (CommitteeRoleRuleData data : datas) {
            map.put(data.role, CommitteeRoleRule.builder()
                    .minMembers(data.minMembers)
                    .maxMembers(data.maxMembers)
                    .externalAllowed(data.externalAllowed)
                    .requiredDegrees(data.requiredDegrees)
                    .build());
        }
        return map;
    }

    private static class CommitteeRoleRuleData {
        public final CommitteeRole role;
        public final int minMembers;
        public final int maxMembers;
        public final boolean externalRequired;
        public final boolean externalAllowed;
        public final List<AcademicDegree> requiredDegrees;

        public CommitteeRoleRuleData(CommitteeRole role,
                                     int minMembers,
                                     int maxMembers,
                                     boolean externalRequired,
                                     boolean externalAllowed,
                                     List<AcademicDegree> requiredDegrees) {
            this.role = role;
            this.minMembers = minMembers;
            this.maxMembers = maxMembers;
            this.externalRequired = externalRequired;
            this.externalAllowed = externalAllowed;
            this.requiredDegrees = requiredDegrees;     
        }
    }
}