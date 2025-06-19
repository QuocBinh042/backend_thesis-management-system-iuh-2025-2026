package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.Faculty;
import vn.fit.iuh.thesis_service.repositories.FacultyRepository;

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
                        .id("MECH")
                        .code("MECH")
                        .name("Khoa Công nghệ Cơ khí")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("IT")
                        .code("IT")
                        .name("Khoa Công nghệ Thông tin")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("ELEC")
                        .code("ELEC")
                        .name("Khoa Công nghệ Điện")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("ELECTRONICS")
                        .code("ELECTRONICS")
                        .name("Khoa Công nghệ Điện tử")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("DYNAMICS")
                        .code("DYNAMICS")
                        .name("Khoa Công nghệ Động lực")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("HEAT")
                        .code("HEAT")
                        .name("Khoa Công nghệ Nhiệt – Lạnh")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("GARMENT")
                        .code("GARMENT")
                        .name("Khoa Công nghệ May – Thời trang")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("CHEM")
                        .code("CHEM")
                        .name("Khoa Công nghệ Hóa học")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("BASIC")
                        .code("BASIC")
                        .name("Khoa Khoa học Cơ bản")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("LAW")
                        .code("LAW")
                        .name("Khoa Luật và Khoa học Chính trị")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("LANG")
                        .code("LANG")
                        .name("Khoa Ngoại ngữ")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("BUSINESS")
                        .code("BUSINESS")
                        .name("Khoa Quản trị Kinh doanh")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("COMMERCE")
                        .code("COMMERCE")
                        .name("Khoa Thương mại – Du lịch")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("FIN_ACC")
                        .code("FIN_ACC")
                        .name("Viện Tài chính – Kế toán")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("INT_POSTGRAD")
                        .code("INT_POSTGRAD")
                        .name("Viện Đào tạo Quốc tế và Sau Đại học")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("BIO_FOOD")
                        .code("BIO_FOOD")
                        .name("Viện Công nghệ Sinh học và Thực phẩm")
                        .isActive(true)
                        .build(),
                Faculty.builder()
                        .id("ENV_MGMT")
                        .code("ENV_MGMT")
                        .name("Viện Khoa học Công nghệ và Quản lý Môi trường")
                        .isActive(true)
                        .build()
        );

        facultyRepository.saveAll(faculties);
        log.info("Initialized {} faculties", faculties.size());
    }
} 