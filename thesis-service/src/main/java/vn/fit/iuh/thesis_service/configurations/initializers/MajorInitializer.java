package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.Major;
import vn.fit.iuh.thesis_service.repositories.MajorRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorInitializer.java
 * @date 6/11/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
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
                Major.builder()
                        .departmentId("ENV")
                        .code("8850101")
                        .name("Quản lý tài nguyên và môi trường")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("ENV")
                        .code("8520320")
                        .name("Kỹ thuật môi trường")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("MECH")
                        .code("8520103")
                        .name("Kỹ thuật cơ khí")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("CHEM")
                        .code("8520301")
                        .name("Kỹ thuật hóa học")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("CHEM")
                        .code("8440118")
                        .name("Hóa phân tích")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("ELEC")
                        .code("8520201")
                        .name("Kỹ thuật điện")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("ELEC")
                        .code("8520203")
                        .name("Kỹ thuật điện tử")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("AUTO")
                        .code("8520130")
                        .name("Kỹ thuật ô tô")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("MECH")
                        .code("8520115")
                        .name("Kỹ thuật nhiệt")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("CS")
                        .code("8480101")
                        .name("Khoa học máy tính")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("FOOD")
                        .code("8540101")
                        .name("Công nghệ thực phẩm")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("BIO")
                        .code("8420201")
                        .name("Công nghệ sinh học")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("ACC")
                        .code("8340301")
                        .name("Kế toán")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("FIN")
                        .code("8340201")
                        .name("Tài chính ngân hàng")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("BUS")
                        .code("8340101")
                        .name("Quản trị kinh doanh")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("BUS")
                        .code("8340101")
                        .name("Chuyên ngành Thương mại Điện tử")
                        .isActive(true)
                        .build(),
                Major.builder()
                        .departmentId("LANG")
                        .code("8220201")
                        .name("Ngôn ngữ Anh")
                        .isActive(true)
                        .build()
        );

        majorRepository.saveAll(majors);
        log.info("Initialized {} majors", majors.size());
    }
}
