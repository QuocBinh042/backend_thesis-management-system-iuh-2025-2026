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
                        .intakePeriod("2022-2024")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .isActive(true)
                        .committeeRulesByStage(committeeRulesMap.get(MasterTrack.RESEARCH))
                        .supervisorConstraint(supConMaster)
                        .reviewPolicy(reviewPolicyMasterResearch)
                        .build(),

                ProgramVersion.builder()
                        .programId(progMasterApplicationId)
                        .degreeLevel(DegreeLevel.MASTER)
                        .track(MasterTrack.APPLICATION)
                        .name("ThS Ứng dụng – Ver 2025 (TT23/QĐ1052)")
                        .intakePeriod("2022-2024")
                        .regulationDocument("Thông tư 23/2021/TT-BGDĐT và Quyết định 1052/QĐ-ĐHCN ngày 19/6/2023")
                        .isActive(true)
                        .committeeRulesByStage(committeeRulesMap.get(MasterTrack.APPLICATION))
                        .supervisorConstraint(supConMaster)
                        .reviewPolicy(reviewPolicyMasterApplication)
                        .build(),

                ProgramVersion.builder()
                        .programId(progDoctoralId)
                        .degreeLevel(DegreeLevel.DOCTORAL)
                        .track(null)
                        .name("Tiến sĩ – Ver 2025 (TT18/QĐ1053)")
                        .intakePeriod("2025-2029")
                        .regulationDocument("Thông tư 18/2021/TT-BGDĐT và Quyết định 1053/QĐ-ĐHCN ngày 19/6/2023")
                        .isActive(true)
                        .committeeRulesByStage(committeeRulesMap.get(null))
                        .supervisorConstraint(supConDoctoral)
                        .reviewPolicy(reviewPolicyDoctoral)
                        .build()
        );

        programVersionRepository.saveAll(programVersions);
    }
}
