package vn.fit.iuh.thesis_service.configurations.initializers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.repositories.academic.SupervisorConstraintRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final ProgramRepository programRepository;
    private final CommitteeRulesInitializer committeeRulesInitializer;
    private final ReviewPolicyInitializer reviewPolicyInitializer;
    private final ProgramInitializer programInitializer;
    private final CohortInitializer cohortInitializer;
    private final MajorInitializer majorInitializer;
    private final FacultyInitializer facultyInitializer;
    private final ClassGroupInitializer classGroupInitializer;
    private final TopicInitializer topicInitializer;
    private final SupervisorConstraintInitializer supervisorConstraintInitializer;
    private final SupervisorConstraintRepository supervisorConstraintRepository;

    @PostConstruct
    public void init() {

        if (programRepository.count() > 0) {
            log.info("Dữ liệu đã được khởi tạo");
            return;
        }
        log.info("Bắt đầu khởi tạo dữ liệu...");

        try {
            // Phase 1: Khởi tạo cấu trúc cơ bản của trường
            log.info("=== Phase 1: Khởi tạo cấu trúc cơ bản của trường ===");
            log.info("Khởi tạo Faculty...");
            facultyInitializer.initFaculties();

            log.info("Khởi tạo Major...");
            majorInitializer.initMajors();

            // Phase 2: Khởi tạo các quy tắc và chính sách
            log.info("=== Phase 2: Khởi tạo các quy tắc và chính sách ===");
            log.info("Khởi tạo CommitteeRulesByStage...");
            var committeeRulesMap = committeeRulesInitializer.initAllCommitteeRules();

            log.info("Khởi tạo ReviewPolicy...");
            var reviewPolicyMasterResearch = reviewPolicyInitializer.initMasterResearchReviewPolicy();
            var reviewPolicyMasterApplication = reviewPolicyInitializer.initMasterApplicationReviewPolicy();
            var reviewPolicyDoctoral = reviewPolicyInitializer.initDoctoralReviewPolicy();

            log.info("Khởi tạo SupervisorConstraint...");
            var supervisorConstraintMaster = supervisorConstraintInitializer.initMasterSupervisorConstraint();
            var supervisorConstraintDoctoral = supervisorConstraintInitializer.initDoctoralSupervisorConstraint();
            // Lưu vào database nếu chưa có
            if (supervisorConstraintRepository.count() == 0) {
                supervisorConstraintMaster = supervisorConstraintRepository.save(supervisorConstraintMaster);
                supervisorConstraintDoctoral = supervisorConstraintRepository.save(supervisorConstraintDoctoral);
            } else {
                // Nếu đã có, lấy lại bản ghi đầu tiên cho mỗi loại (giả sử chỉ có 1 bản ghi cho mỗi loại)
                supervisorConstraintMaster = supervisorConstraintRepository.findAll().stream().findFirst().orElse(supervisorConstraintMaster);
                supervisorConstraintDoctoral = supervisorConstraintRepository.findAll().stream().skip(1).findFirst().orElse(supervisorConstraintDoctoral);
            }

            // Phase 3: Khởi tạo chương trình đào tạo
            log.info("=== Phase 3: Khởi tạo chương trình đào tạo ===");
            log.info("Khởi tạo Program...");
            programInitializer.initPrograms();

            log.info("Khởi tạo ProgramVersion...");
            programInitializer.initProgramVersions(
                    committeeRulesMap,
                    supervisorConstraintMaster,
                    supervisorConstraintDoctoral,
                    reviewPolicyMasterResearch,
                    reviewPolicyMasterApplication,
                    reviewPolicyDoctoral
            );

            log.info("Khởi tạo Cohort...");
            cohortInitializer.initCohorts();

            // Phase 4: Khởi tạo thông tin người dùng
            log.info("=== Phase 4: Khởi tạo thông tin người dùng ===");

            // Phase 5: Khởi tạo thông tin lớp học và sinh viên
            log.info("=== Phase 5: Khởi tạo thông tin lớp học và sinh viên ===");
            log.info("Khởi tạo ClassGroup...");
            classGroupInitializer.initClassGroups();

            // Phase 6: Khởi tạo đề tài
            log.info("=== Phase 6: Khởi tạo đề tài ===");
            log.info("Khởi tạo Topic...");
            topicInitializer.initTopics();

            log.info("=== Hoàn thành khởi tạo dữ liệu! ===");
        } catch (Exception e) {
            log.error("Lỗi trong quá trình khởi tạo dữ liệu: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể khởi tạo dữ liệu: " + e.getMessage(), e);
        }
    }
}