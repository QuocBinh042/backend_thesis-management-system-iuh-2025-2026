package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.Major;
import vn.fit.iuh.thesis_service.repositories.MajorRepository;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MajorInitializer {

    private final MajorRepository majorRepository;

    public void initMajors() {
        if (majorRepository.count() > 0) {
            log.info("Majors already initialized");
            return;
        }

        log.info("Initializing majors...");

        List<Major> majors = List.of(
                Major.builder().facultyId("ENV_MGMT").facultyName("Viện Khoa học Công nghệ và Quản lý Môi trường").code("8850101").name("Quản lý tài nguyên và môi trường").isActive(true).build(),
                Major.builder().facultyId("ENV_MGMT").facultyName("Viện Khoa học Công nghệ và Quản lý Môi trường").code("8520320").name("Kỹ thuật môi trường").isActive(true).build(),
                Major.builder().facultyId("MECH").facultyName("Khoa Công nghệ Cơ khí").code("8520103").name("Kỹ thuật cơ khí").isActive(true).build(),
                Major.builder().facultyId("CHEM").facultyName("Khoa Công nghệ Hóa học").code("8520301").name("Kỹ thuật hóa học").isActive(true).build(),
                Major.builder().facultyId("CHEM").facultyName("Khoa Công nghệ Hóa học").code("8440118").name("Hóa phân tích").isActive(true).build(),
                Major.builder().facultyId("ELEC").facultyName("Khoa Công nghệ Điện").code("8520201").name("Kỹ thuật điện").isActive(true).build(),
                Major.builder().facultyId("ELECTRONICS").facultyName("Khoa Công nghệ Điện tử").code("8520203").name("Kỹ thuật điện tử").isActive(true).build(),
                Major.builder().facultyId("MECH").facultyName("Khoa Công nghệ Cơ khí").code("8520130").name("Kỹ thuật ô tô").isActive(true).build(),
                Major.builder().facultyId("HEAT").facultyName("Khoa Công nghệ Nhiệt – Lạnh").code("8520115").name("Kỹ thuật nhiệt").isActive(true).build(),
                Major.builder().facultyId("IT").facultyName("Khoa Công nghệ Thông tin").code("8480101").name("Khoa học máy tính").isActive(true).build(),
                Major.builder().facultyId("BIO_FOOD").facultyName("Viện Công nghệ Sinh học và Thực phẩm").code("8540101").name("Công nghệ thực phẩm").isActive(true).build(),
                Major.builder().facultyId("BIO_FOOD").facultyName("Viện Công nghệ Sinh học và Thực phẩm").code("8420201").name("Công nghệ sinh học").isActive(true).build(),
                Major.builder().facultyId("FIN_ACC").facultyName("Viện Tài chính – Kế toán").code("8340301").name("Kế toán").isActive(true).build(),
                Major.builder().facultyId("FIN_ACC").facultyName("Viện Tài chính – Kế toán").code("8340201").name("Tài chính ngân hàng").isActive(true).build(),
                Major.builder().facultyId("BUSINESS").facultyName("Khoa Quản trị Kinh doanh").code("8340101").name("Quản trị kinh doanh").isActive(true).build(),
                Major.builder().facultyId("COMMERCE").facultyName("Khoa Thương mại – Du lịch").code("8340101").name("Chuyên ngành Thương mại Điện tử").isActive(true).build(),
                Major.builder().facultyId("LANG").facultyName("Khoa Ngoại ngữ").code("8220201").name("Ngôn ngữ Anh").isActive(true).build()
        );

        majorRepository.saveAll(majors);
        log.info("Initialized {} majors", majors.size());
    }
}
