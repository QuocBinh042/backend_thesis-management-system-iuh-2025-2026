package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MajorInitializer {

    private final MajorRepository majorRepository;
    private final FacultyRepository facultyRepository;

    public void initMajors() {
        if (majorRepository.count() > 0) {
            log.info("Majors already initialized");
        } else {
            log.info("Initializing majors…");

            Map<String, String> facultyCodeToId = facultyRepository.findAll().stream()
                    .collect(Collectors.toMap(Faculty::getCode, Faculty::getId));

            List<Major> majors = List.of(
                    Major.builder()
                            .facultyId(facultyCodeToId.get("ENV_MGMT"))
                            .facultyName("Viện Khoa học Công nghệ và Quản lý Môi trường")
                            .code("8850101")
                            .name("Quản lý tài nguyên và môi trường")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("ENV_MGMT"))
                            .facultyName("Viện Khoa học Công nghệ và Quản lý Môi trường")
                            .code("8520320")
                            .name("Kỹ thuật môi trường")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("MECH"))
                            .facultyName("Khoa Công nghệ Cơ khí")
                            .code("8520103")
                            .name("Kỹ thuật cơ khí")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("CHEM"))
                            .facultyName("Khoa Công nghệ Hóa học")
                            .code("8520301")
                            .name("Kỹ thuật hóa học")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("CHEM"))
                            .facultyName("Khoa Công nghệ Hóa học")
                            .code("8440118")
                            .name("Hóa phân tích")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("ELEC"))
                            .facultyName("Khoa Công nghệ Điện")
                            .code("8520201")
                            .name("Kỹ thuật điện")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("ELECTRONICS"))
                            .facultyName("Khoa Công nghệ Điện tử")
                            .code("8520203")
                            .name("Kỹ thuật điện tử")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("MECH"))
                            .facultyName("Khoa Công nghệ Cơ khí")
                            .code("8520130")
                            .name("Kỹ thuật ô tô")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("HEAT"))
                            .facultyName("Khoa Công nghệ Nhiệt – Lạnh")
                            .code("8520115")
                            .name("Kỹ thuật nhiệt")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("IT"))
                            .facultyName("Khoa Công nghệ Thông tin")
                            .code("8480101")
                            .name("Khoa học máy tính")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("BIO_FOOD"))
                            .facultyName("Viện Công nghệ Sinh học và Thực phẩm")
                            .code("8540101")
                            .name("Công nghệ thực phẩm")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("BIO_FOOD"))
                            .facultyName("Viện Công nghệ Sinh học và Thực phẩm")
                            .code("8420201")
                            .name("Công nghệ sinh học")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("FIN_ACC"))
                            .facultyName("Viện Tài chính – Kế toán")
                            .code("8340301")
                            .name("Kế toán")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("FIN_ACC"))
                            .facultyName("Viện Tài chính – Kế toán")
                            .code("8340201")
                            .name("Tài chính ngân hàng")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("BUSINESS"))
                            .facultyName("Khoa Quản trị Kinh doanh")
                            .code("8340101")
                            .name("Quản trị kinh doanh")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("COMMERCE"))
                            .facultyName("Khoa Thương mại – Du lịch")
                            .code("8340101")
                            .name("Chuyên ngành Thương mại Điện tử")
                            .isActive(true)
                            .build(),
                    Major.builder()
                            .facultyId(facultyCodeToId.get("LANG"))
                            .facultyName("Khoa Ngoại ngữ")
                            .code("8220201")
                            .name("Ngôn ngữ Anh")
                            .isActive(true)
                            .build()
            );

            // Lọc bỏ các major đã tồn tại theo code + facultyId
            List<Major> majorsToSave = majors.stream()
                    .filter(major -> !majorRepository.existsByCodeAndFacultyId(major.getCode(), major.getFacultyId()))
                    .toList();

            if (!majorsToSave.isEmpty()) {
                majorRepository.saveAll(majorsToSave);
                log.info("Initialized {} majors ({} new)", majors.size(), majorsToSave.size());
            } else {
                log.info("No new majors to initialize. All majors already exist.");
            }
        }

        log.info("Updating faculties with their major IDs…");
        Map<String, List<String>> facultyIdToMajorIds = majorRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Major::getFacultyId,
                        Collectors.mapping(Major::getId, Collectors.toList())
                ));

        List<Faculty> updatedFaculties = facultyRepository.findAll().stream()
                .peek(faculty -> {
                    List<String> majorIds = facultyIdToMajorIds.getOrDefault(faculty.getId(), List.of());
                    faculty.setMajors(majorIds);
                })
                .toList();

        facultyRepository.saveAll(updatedFaculties);
        log.info("Updated {} faculties with major IDs", updatedFaculties.size());
    }
}
