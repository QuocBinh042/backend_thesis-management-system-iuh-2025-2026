package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClassGroupInitializer {

    private final ClassGroupRepository classGroupRepository;
    private final CohortRepository cohortRepository;
    private final MajorRepository majorRepository;
    private final FacultyRepository facultyRepository;
    private final ProgramVersionRepository programVersionRepository;

    public void initClassGroups() {
        if (classGroupRepository.count() > 0) {
            log.info("Class groups already initialized");
            return;
        }

        log.info("Initializing class groups...");

        Map<String, String> facultyCodeToId = facultyRepository.findAll().stream()
                .collect(Collectors.toMap(Faculty::getCode, Faculty::getId));

        String cohortMasterId = getCohortIdByName("2022-2023");
        String cohortDocId = getCohortIdByName("2023-2026");

        log.info("Thạc sĩ cohortId = {}, Tiến sĩ cohortId = {}", cohortMasterId, cohortDocId);
        List<ClassGroup> groups = List.of(
                ClassGroup.builder()
                        .code("CHQLTM12A")
                        .name("Quản lý tài nguyên và môi trường K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8850101", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQLTM12B")
                        .name("Quản lý tài nguyên và môi trường K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8850101", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTM12A")
                        .name("Kỹ thuật môi trường K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520320", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTM12B")
                        .name("Kỹ thuật môi trường K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520320", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKT12A")
                        .name("Kỹ thuật cơ khí K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520103", facultyCodeToId.get("MECH")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHH12A")
                        .name("Kỹ thuật hóa học K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520301", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHH12B")
                        .name("Kỹ thuật hóa học K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520301", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHP12A")
                        .name("Hóa phân tích K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8440118", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHP12B")
                        .name("Hóa phân tích K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8440118", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKD12A")
                        .name("Kỹ thuật điện K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520201", facultyCodeToId.get("ELEC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKD12B")
                        .name("Kỹ thuật điện K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520201", facultyCodeToId.get("ELEC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTĐ12A")
                        .name("Kỹ thuật điện tử K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520203", facultyCodeToId.get("ELECTRONICS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTĐ12B")
                        .name("Kỹ thuật điện tử K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8520203", facultyCodeToId.get("ELECTRONICS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKHMT12A")
                        .name("Khoa học máy tính K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8480101", facultyCodeToId.get("IT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKHMT12B")
                        .name("Khoa học máy tính K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8480101", facultyCodeToId.get("IT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHCNTP12A")
                        .name("Công nghệ thực phẩm K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8540101", facultyCodeToId.get("BIO_FOOD")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHCNTP12B")
                        .name("Công nghệ thực phẩm K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8540101", facultyCodeToId.get("BIO_FOOD")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTOA12A")
                        .name("Kế toán K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340301", facultyCodeToId.get("FIN_ACC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTOA12B")
                        .name("Kế toán K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340301", facultyCodeToId.get("FIN_ACC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQTKD12A")
                        .name("Quản trị kinh doanh K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQTKD12B")
                        .name("Quản trị kinh doanh K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHTMĐT12A")
                        .name("Chuyên ngành Thương mại điện tử K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("COMMERCE")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHTMĐT12B")
                        .name("Chuyên ngành Thương mại điện tử K12B")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("COMMERCE")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHNNAN12A")
                        .name("Ngôn ngữ Anh K12A")
                        .cohortId(cohortMasterId)
                        .majorId(getMajorIdByCodeAndFaculty("8220201", facultyCodeToId.get("LANG")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSQLTM7A")
                        .name("Nghiên cứu sinh Quản lý tài nguyên và môi trường K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8850101", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSKT7A")
                        .name("Nghiên cứu sinh Kỹ thuật cơ khí K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8520103", facultyCodeToId.get("MECH")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSHH7A")
                        .name("Nghiên cứu sinh Kỹ thuật hóa học K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8520301", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSHP7A")
                        .name("Nghiên cứu sinh Hóa phân tích K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8440118", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSKD7A")
                        .name("Nghiên cứu sinh Kỹ thuật điện K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8520201", facultyCodeToId.get("ELEC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSKTĐ7A")
                        .name("Nghiên cứu sinh Kỹ thuật điện tử K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8520203", facultyCodeToId.get("ELECTRONICS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSKHMT7B")
                        .name("Nghiên cứu sinh Khoa học máy tính K7B")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8480101", facultyCodeToId.get("IT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSCNTP7A")
                        .name("Nghiên cứu sinh Công nghệ thực phẩm K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8540101", facultyCodeToId.get("BIO_FOOD")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSKT7A-ACC")
                        .name("Nghiên cứu sinh Kế toán K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8340301", facultyCodeToId.get("FIN_ACC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSQT8A")
                        .name("Nghiên cứu sinh Quản trị kinh doanh K8A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("NCSQT8B")
                        .name("Nghiên cứu sinh Quản trị kinh doanh K8B")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build()
        );

        classGroupRepository.saveAll(groups);
        log.info("Initialized {} class groups", groups.size());
    }

    private String getCohortIdByName(String name) {
        log.info("getCohortIdByName {}", name);
        List<Cohort> cohorts = cohortRepository.findCohortByName(name);
        if (cohorts == null || cohorts.isEmpty()) {
            throw new IllegalStateException("Không tìm thấy cohort với tên: " + name);
        }
        return cohorts.get(0).getId();
    }

    private String getMajorIdByCodeAndFaculty(String code, String facultyId) {
        var majors = majorRepository.findAllByCode(code);
        if (majors == null || majors.isEmpty())
            throw new IllegalStateException("Không tìm thấy major với code: " + code);
        if (majors.size() == 1) return majors.get(0).getId();
        return majors.stream()
                .filter(m -> m.getFacultyId().equals(facultyId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy major với code: " + code + " và facultyId: " + facultyId))
                .getId();
    }
}
