package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.*;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.domain.value.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.value.SupervisorConstraint;
import vn.fit.iuh.thesis_service.repositories.*;

import java.time.Instant;
import java.util.List;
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

    private static final Instant CREATED_AT = Instant.parse("2024-10-01T08:00:00Z");

    private final ProgramRepository programRepository;
    private final ProgramVersionRepository programVersionRepository;

    public void initProgramVersions(
            CommitteeRulesByStage committeeRulesByStage,
            SupervisorConstraint supConMaster,
            SupervisorConstraint supConDoctoral,
            ReviewPolicy reviewPolicyMasterResearch,
            ReviewPolicy reviewPolicyMasterApplication,
            ReviewPolicy reviewPolicyDoctoral) {
        ProgramVersion masterResearch = createProgramVersion(
                "ver-master-research-01",
                "prog-master-research",
                "Phiên bản Nghiên cứu 2025-2027",
                "2025 - 2027",
                MasterTrack.RESEARCH,
                "Thông tư 01/2025/TT-BGDĐT",
                committeeRulesByStage,
                supConMaster,
                reviewPolicyMasterResearch
        );

        ProgramVersion masterApplication = createProgramVersion(
                "ver-master-application-01",
                "prog-master-application",
                "Phiên bản Ứng dụng 2025-2027",
                "2025 - 2027",
                MasterTrack.APPLICATION,
                "Thông tư 05/2025/TT-BGDĐT",
                committeeRulesByStage,
                supConMaster,
                reviewPolicyMasterApplication
        );

        ProgramVersion doctoral = createProgramVersion(
                "ver-doctoral-01",
                "prog-doctoral",
                "Phiên bản Tiến sĩ 2025-2029",
                "2025 - 2029",
                null,
                "Quyết định 10/QĐ-BGDĐT",
                committeeRulesByStage,
                supConDoctoral,
                reviewPolicyDoctoral
        );

        programVersionRepository.saveAll(List.of(masterResearch, masterApplication, doctoral));
    }

    public void initPrograms() {
        Program masterResearch = createProgram(
                "prog-master-research",
                DegreeLevel.MASTER,
                MasterTrack.RESEARCH,
                "Thạc sĩ - Nghiên cứu",
                "Chương trình Thạc sĩ hướng Nghiên cứu"
        );

        Program masterApplication = createProgram(
                "prog-master-application",
                DegreeLevel.MASTER,
                MasterTrack.APPLICATION,
                "Thạc sĩ - Ứng dụng",
                "Chương trình Thạc sĩ hướng Ứng dụng"
        );

        Program doctoral = createProgram(
                "prog-doctoral",
                DegreeLevel.DOCTORAL,
                null,
                "Tiến sĩ",
                "Chương trình Tiến sĩ"
        );

        programRepository.saveAll(List.of(masterResearch, masterApplication, doctoral));
    }

    private ProgramVersion createProgramVersion(
            String id,
            String programId,
            String name,
            String intakePeriod,
            MasterTrack track,
            String regulationDocument,
            CommitteeRulesByStage committeeRules,
            SupervisorConstraint supervisorConstraint,
            ReviewPolicy reviewPolicy) {
        ProgramVersion version = new ProgramVersion();
        version.setId(id);
        version.setProgramId(programId);
        version.setName(name);
        version.setIntakePeriod(intakePeriod);
        version.setRegulationDocument(regulationDocument);
        version.setCommitteeRulesByStage(committeeRules);
        version.setSupervisorConstraint(supervisorConstraint);
        version.setReviewPolicy(reviewPolicy);
        version.setCreatedAt(CREATED_AT);
        return version;
    }

        private Program createProgram(String id, DegreeLevel degreeLevel, MasterTrack track, String name, String description) {
        Program program = new Program();
        program.setId(id);
        program.setDegreeLevel(degreeLevel);
        program.setTrack(track);
        program.setName(name);
        program.setDescription(description);
        return program;
    }

    public void initProgramVersions(CommitteeRulesByStage committeeRulesByStage, ReviewPolicy reviewPolicyMasterResearch, ReviewPolicy reviewPolicyMasterApplication, ReviewPolicy reviewPolicyDoctoral) {

    }
}
