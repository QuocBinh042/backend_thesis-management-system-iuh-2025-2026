package vn.fit.iuh.thesis_service.configurations.initializers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.repositories.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final ProgramRepository programRepository;
    private final CommitteeRulesInitializer committeeRulesInitializer;
    private final SupervisorConstraintInitializer supervisorConstraintInitializer;
    private final ReviewPolicyInitializer reviewPolicyInitializer;
    private final ProgramInitializer programInitializer;
    private final CohortInitializer cohortInitializer;

    @PostConstruct
    public void init() {
        if (programRepository.count() > 0) {
            log.info("Dữ liệu đã được khởi tạo");
            return;
        }

        // Khởi tạo CommitteeRulesByStage
        var committeeRulesByStage = committeeRulesInitializer.initCommitteeRules();

        // Khởi tạo SupervisorConstraint
        var supConMaster = supervisorConstraintInitializer.initMasterSupervisorConstraint();
        var supConDoctoral = supervisorConstraintInitializer.initDoctoralSupervisorConstraint();

        // Khởi tạo ReviewPolicy
        var reviewPolicyMasterResearch = reviewPolicyInitializer.initMasterResearchReviewPolicy();
        var reviewPolicyMasterApplication = reviewPolicyInitializer.initMasterApplicationReviewPolicy();
        var reviewPolicyDoctoral = reviewPolicyInitializer.initDoctoralReviewPolicy();

        // Khởi tạo ProgramVersion
        programInitializer.initProgramVersions(
                committeeRulesByStage,
                supConMaster,
                supConDoctoral,
                reviewPolicyMasterResearch,
                reviewPolicyMasterApplication,
                reviewPolicyDoctoral
        );

        // Khởi tạo Program
        programInitializer.initPrograms();

        // Khởi tạo Cohort
        cohortInitializer.initCohorts();
    }
}