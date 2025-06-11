package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.ClassGroup;
import vn.fit.iuh.thesis_service.repositories.ClassGroupRepository;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClassGroupInitializer {

    private final ClassGroupRepository classGroupRepository;

    public void initClassGroups() {
        if (classGroupRepository.count() > 0) {
            log.info("Class groups already initialized");
            return;
        }

        log.info("Initializing class groups...");

        List<ClassGroup> groups = new ArrayList<>();

        // === Lớp Thạc sĩ ===
        // Danh sách ngành Thạc sĩ 17 ngành, có ứng dụng và nghiên cứu

        String cohortApp = "cohort-master-application-2025";
        String cohortRes = "cohort-master-research-2025";

        // Danh sách lớp Thạc sĩ
        groups.add(ClassGroup.builder()
                .code("CHQLTM25A")
                .name("Quản lý tài nguyên và môi trường K25A")
                .cohortId(cohortApp)
                .majorId("8850101")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHQLTM25B")
                .name("Quản lý tài nguyên và môi trường K25B")
                .cohortId(cohortRes)
                .majorId("8850101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKTM25A")
                .name("Kỹ thuật môi trường K25A")
                .cohortId(cohortApp)
                .majorId("8520320")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHKTM25B")
                .name("Kỹ thuật môi trường K25B")
                .cohortId(cohortRes)
                .majorId("8520320")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKT25A")
                .name("Kỹ thuật cơ khí K25A")
                .cohortId(cohortApp)
                .majorId("8520103")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHHH25A")
                .name("Kỹ thuật hóa học K25A")
                .cohortId(cohortApp)
                .majorId("8520301")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHHH25B")
                .name("Kỹ thuật hóa học K25B")
                .cohortId(cohortRes)
                .majorId("8520301")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHHP25A")
                .name("Hóa phân tích K25A")
                .cohortId(cohortApp)
                .majorId("9440118")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHHP25B")
                .name("Hóa phân tích K25B")
                .cohortId(cohortRes)
                .majorId("9440118")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKD25A")
                .name("Kỹ thuật điện K25A")
                .cohortId(cohortApp)
                .majorId("9520201")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHKD25B")
                .name("Kỹ thuật điện K25B")
                .cohortId(cohortRes)
                .majorId("9520201")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKTĐ25A")
                .name("Kỹ thuật điện tử K25A")
                .cohortId(cohortApp)
                .majorId("9520203")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHKTĐ25B")
                .name("Kỹ thuật điện tử K25B")
                .cohortId(cohortRes)
                .majorId("9520203")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKHMT25A")
                .name("Khoa học máy tính K25A")
                .cohortId(cohortApp)
                .majorId("9480101")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHKHMT25B")
                .name("Khoa học máy tính K25B")
                .cohortId(cohortRes)
                .majorId("9480101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHCNTP25A")
                .name("Công nghệ thực phẩm K25A")
                .cohortId(cohortApp)
                .majorId("9540101")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHCNTP25B")
                .name("Công nghệ thực phẩm K25B")
                .cohortId(cohortRes)
                .majorId("9540101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHKT25A")
                .name("Kế toán K25A")
                .cohortId(cohortApp)
                .majorId("9340301")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHKT25B")
                .name("Kế toán K25B")
                .cohortId(cohortRes)
                .majorId("9340301")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHQTKD25A")
                .name("Quản trị kinh doanh K25A")
                .cohortId(cohortApp)
                .majorId("9340101")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHQTKD25B")
                .name("Quản trị kinh doanh K25B")
                .cohortId(cohortRes)
                .majorId("9340101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHTMĐT25A")
                .name("Chuyên ngành Thương mại điện tử K25A")
                .cohortId(cohortApp)
                .majorId("8340101")
                .isActive(true)
                .build());
        groups.add(ClassGroup.builder()
                .code("CHTMĐT25B")
                .name("Chuyên ngành Thương mại điện tử K25B")
                .cohortId(cohortRes)
                .majorId("8340101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("CHNNAN25A")
                .name("Ngôn ngữ Anh K25A")
                .cohortId(cohortApp)
                .majorId("8220201")
                .isActive(true)
                .build());

        // === Lớp Tiến sĩ ===
        String cohortDoctoral = "cohort-doctoral-2025";

        groups.add(ClassGroup.builder()
                .code("NCSQLTM25A")
                .name("Nghiên cứu sinh Quản lý tài nguyên và môi trường K25A")
                .cohortId(cohortDoctoral)
                .majorId("9850101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSKT25A")
                .name("Nghiên cứu sinh Kỹ thuật cơ khí K25A")
                .cohortId(cohortDoctoral)
                .majorId("9520103")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSHH25A")
                .name("Nghiên cứu sinh Kỹ thuật hóa học K25A")
                .cohortId(cohortDoctoral)
                .majorId("9520301")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSHP25A")
                .name("Nghiên cứu sinh Hóa phân tích K25A")
                .cohortId(cohortDoctoral)
                .majorId("9440118")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSKD25A")
                .name("Nghiên cứu sinh Kỹ thuật điện K25A")
                .cohortId(cohortDoctoral)
                .majorId("9520201")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSKTĐ25A")
                .name("Nghiên cứu sinh Kỹ thuật điện tử K25A")
                .cohortId(cohortDoctoral)
                .majorId("9520203")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSKHMT25A")
                .name("Nghiên cứu sinh Khoa học máy tính K25A")
                .cohortId(cohortDoctoral)
                .majorId("9480101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSCNTP25A")
                .name("Nghiên cứu sinh Công nghệ thực phẩm K25A")
                .cohortId(cohortDoctoral)
                .majorId("9540101")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSKT25A")
                .name("Nghiên cứu sinh Kế toán K25A")
                .cohortId(cohortDoctoral)
                .majorId("9340301")
                .isActive(true)
                .build());

        groups.add(ClassGroup.builder()
                .code("NCSQTKD25A")
                .name("Nghiên cứu sinh Quản trị kinh doanh K25A")
                .cohortId(cohortDoctoral)
                .majorId("9340101")
                .isActive(true)
                .build());

        classGroupRepository.saveAll(groups);
        log.info("Initialized {} class groups", groups.size());
    }
}
