package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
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

        String cohortAppId = getCohortIdByName("2022-2024", MasterTrack.APPLICATION);
        String cohortResId = getCohortIdByName("2022-2024", MasterTrack.RESEARCH);
        String cohortDocId = getCohortIdByName("2025-2029", null);

        log.info("Thạc sĩ cohortId = {}, Tiến sĩ cohortId = {}", cohortAppId, cohortDocId);
        List<ClassGroup> groups = List.of(
                ClassGroup.builder()
                        .code("CHQLTM25A")
                        .name("Quản lý tài nguyên và môi trường K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8850101", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQLTM25B")
                        .name("Quản lý tài nguyên và môi trường K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8850101", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTM25A")
                        .name("Kỹ thuật môi trường K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8520320", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTM25B")
                        .name("Kỹ thuật môi trường K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8520320", facultyCodeToId.get("ENV_MGMT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKT25A")
                        .name("Kỹ thuật cơ khí K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8520103", facultyCodeToId.get("MECH")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHH25A")
                        .name("Kỹ thuật hóa học K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8520301", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHH25B")
                        .name("Kỹ thuật hóa học K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8520301", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHP25A")
                        .name("Hóa phân tích K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8440118", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHHP25B")
                        .name("Hóa phân tích K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8440118", facultyCodeToId.get("CHEM")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKD25A")
                        .name("Kỹ thuật điện K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8520201", facultyCodeToId.get("ELEC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKD25B")
                        .name("Kỹ thuật điện K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8520201", facultyCodeToId.get("ELEC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTĐ25A")
                        .name("Kỹ thuật điện tử K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8520203", facultyCodeToId.get("ELECTRONICS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTĐ25B")
                        .name("Kỹ thuật điện tử K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8520203", facultyCodeToId.get("ELECTRONICS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKHMT25A")
                        .name("Khoa học máy tính K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8480101", facultyCodeToId.get("IT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKHMT25B")
                        .name("Khoa học máy tính K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8480101", facultyCodeToId.get("IT")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHCNTP25A")
                        .name("Công nghệ thực phẩm K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8540101", facultyCodeToId.get("BIO_FOOD")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHCNTP25B")
                        .name("Công nghệ thực phẩm K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8540101", facultyCodeToId.get("BIO_FOOD")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTOA25A")
                        .name("Kế toán K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8340301", facultyCodeToId.get("FIN_ACC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHKTOA25B")
                        .name("Kế toán K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8340301", facultyCodeToId.get("FIN_ACC")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQTKD25A")
                        .name("Quản trị kinh doanh K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHQTKD25B")
                        .name("Quản trị kinh doanh K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHTMĐT25A")
                        .name("Chuyên ngành Thương mại điện tử K25A")
                        .cohortId(cohortAppId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("COMMERCE")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHTMĐT25B")
                        .name("Chuyên ngành Thương mại điện tử K25B")
                        .cohortId(cohortResId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("COMMERCE")))
                        .active(true)
                        .build(),
                ClassGroup.builder()
                        .code("CHNNAN25A")
                        .name("Ngôn ngữ Anh K25A")
                        .cohortId(cohortAppId)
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
                        .code("NCSKHMT7A")
                        .name("Nghiên cứu sinh Khoa học máy tính K7A")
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
                        .code("NCSQTKD7A")
                        .name("Nghiên cứu sinh Quản trị kinh doanh K7A")
                        .cohortId(cohortDocId)
                        .majorId(getMajorIdByCodeAndFaculty("8340101", facultyCodeToId.get("BUSINESS")))
                        .active(true)
                        .build()
        );

        classGroupRepository.saveAll(groups);
        log.info("Initialized {} class groups", groups.size());
    }

    private String getCohortIdByName(String name, MasterTrack track) {
        log.info("getCohortIdByName {} track={}", name, track);
        List<Cohort> cohorts = cohortRepository.findCohortByName(name);
        if (cohorts == null || cohorts.isEmpty()) {
            throw new IllegalStateException("Không tìm thấy cohort với tên: " + name);
        }
        for (Cohort cohort : cohorts) {
            if (cohort.getProgramVersionInfo() != null && !cohort.getProgramVersionInfo().isEmpty()) {
                String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
                var programVersionOpt = programVersionRepository.findById(programVersionId);
                if (programVersionOpt.isPresent()) {
                    ProgramVersion pv = programVersionOpt.get();
                    if ((track == null && pv.getTrack() == null) || (track != null && track.equals(pv.getTrack()))) {
                        return cohort.getId();
                    }
                }
            }
        }
        throw new IllegalStateException("Không tìm thấy cohort với tên: " + name + " và track: " + track);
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
