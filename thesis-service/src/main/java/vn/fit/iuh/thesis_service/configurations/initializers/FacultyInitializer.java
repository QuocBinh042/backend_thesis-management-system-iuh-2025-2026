package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyInitializer.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FacultyInitializer {

    private final FacultyRepository facultyRepository;

    public void initFaculties() {
        if (facultyRepository.count() > 0) {
            log.info("Faculties already initialized");
            return;
        }

        log.info("Initializing faculties...");

        List<Faculty> faculties = List.of(
                Faculty.builder()
                        .code("MECH")
                        .name("Khoa Công nghệ Cơ khí")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("IT")
                        .name("Khoa Công nghệ Thông tin")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("ELEC")
                        .name("Khoa Công nghệ Điện")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("ELECTRONICS")
                        .name("Khoa Công nghệ Điện tử")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("DYNAMICS")
                        .name("Khoa Công nghệ Động lực")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("HEAT")
                        .name("Khoa Công nghệ Nhiệt – Lạnh")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("GARMENT")
                        .name("Khoa Công nghệ May – Thời trang")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("CHEM")
                        .name("Khoa Công nghệ Hóa học")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("BASIC")
                        .name("Khoa Khoa học Cơ bản")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("LAW")
                        .name("Khoa Luật và Khoa học Chính trị")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("LANG")
                        .name("Khoa Ngoại ngữ")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("BUSINESS")
                        .name("Khoa Quản trị Kinh doanh")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("COMMERCE")
                        .name("Khoa Thương mại – Du lịch")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("FIN_ACC")
                        .name("Viện Tài chính – Kế toán")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("INT_POSTGRAD")
                        .name("Viện Đào tạo Quốc tế và Sau Đại học")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("BIO_FOOD")
                        .name("Viện Công nghệ Sinh học và Thực phẩm")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .code("ENV_MGMT")
                        .name("Viện Khoa học Công nghệ và Quản lý Môi trường")
                        .isActive(true)
                        .build()
        );

        facultyRepository.saveAll(faculties);
        log.info("Initialized {} faculties", faculties.size());
    }
} 