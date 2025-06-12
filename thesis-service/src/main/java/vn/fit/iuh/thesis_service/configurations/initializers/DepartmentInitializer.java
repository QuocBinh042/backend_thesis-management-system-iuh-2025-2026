package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.Department;
import vn.fit.iuh.thesis_service.repositories.DepartmentRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentInitializer.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DepartmentInitializer {

    private final DepartmentRepository departmentRepository;

    public void initDepartments() {
        if (departmentRepository.count() > 0) {
            log.info("Departments already initialized");
            return;
        }

        log.info("Initializing departments...");

        List<Department> departments = List.of(
                // Các Khoa
                Department.builder()
                        .id("MECH")
                        .code("MECH")
                        .name("Khoa Công nghệ Cơ khí")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("IT")
                        .code("IT")
                        .name("Khoa Công nghệ Thông tin")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("ELEC")
                        .code("ELEC")
                        .name("Khoa Công nghệ Điện")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("ELECTRONICS")
                        .code("ELECTRONICS")
                        .name("Khoa Công nghệ Điện tử")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("DYNAMICS")
                        .code("DYNAMICS")
                        .name("Khoa Công nghệ Động lực")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("HEAT")
                        .code("HEAT")
                        .name("Khoa Công nghệ Nhiệt – Lạnh")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("GARMENT")
                        .code("GARMENT")
                        .name("Khoa Công nghệ May – Thời trang")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("CHEM")
                        .code("CHEM")
                        .name("Khoa Công nghệ Hóa học")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("BASIC")
                        .code("BASIC")
                        .name("Khoa Khoa học Cơ bản")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("LAW")
                        .code("LAW")
                        .name("Khoa Luật và Khoa học Chính trị")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("LANG")
                        .code("LANG")
                        .name("Khoa Ngoại ngữ")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("BUSINESS")
                        .code("BUSINESS")
                        .name("Khoa Quản trị Kinh doanh")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("COMMERCE")
                        .code("COMMERCE")
                        .name("Khoa Thương mại – Du lịch")
                        .isActive(true)
                        .build(),

                // Các Viện
                Department.builder()
                        .id("FIN_ACC")
                        .code("FIN_ACC")
                        .name("Viện Tài chính – Kế toán")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("INT_POSTGRAD")
                        .code("INT_POSTGRAD")
                        .name("Viện Đào tạo Quốc tế và Sau Đại học")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("BIO_FOOD")
                        .code("BIO_FOOD")
                        .name("Viện Công nghệ Sinh học và Thực phẩm")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .id("ENV_MGMT")
                        .code("ENV_MGMT")
                        .name("Viện Khoa học Công nghệ và Quản lý Môi trường")
                        .isActive(true)
                        .build()
        );

        departmentRepository.saveAll(departments);
        log.info("Initialized {} departments", departments.size());
    }
}
