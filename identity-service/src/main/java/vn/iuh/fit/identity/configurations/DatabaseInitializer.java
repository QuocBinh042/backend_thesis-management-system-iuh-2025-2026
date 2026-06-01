package vn.iuh.fit.identity.configurations;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.MasterTrack;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.Role;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {
        private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final RoleRepository roleRepository;
        private final PermissionRepository permissionRepository;

        @Override
        public void run(String... args) throws Exception {
                System.out.println("Initializing database...");
                // addRoleIfNotExists("LECTURER", "Giảng viên", Set.of());
                initializeRoles()
                                .then(initializeDefaultUsers())
                                .then(initializePermissions())
                                .subscribe(
                                                null,
                                                error -> System.err
                                                                .println("Initialization error: " + error.getMessage()),
                                                () -> System.out.println("Database initialization completed."));
        }

        public Mono<Void> initializePermissions() {
                return permissionRepository.count()
                                .flatMap(count -> {
                                        if (count > 0)
                                                return Mono.empty();
                                        System.out.println(
                                                        "No permissions found, initializing with default permissions...");

                                        return permissionRepository.saveAll(Set.of(
                                                        /* start v2 */
                                                        Permission.builder().name("master:register:advisor:internal")
                                                                        .description("Đăng ký người hướng dẫn trong trường")
                                                                        .module("MASTER").build(),
                                                        Permission.builder().name("master:register:advisor:external")
                                                                        .description("Đăng ký người hướng dẫn ngoài trường")
                                                                        .module("MASTER").build(),
                                                        Permission.builder().name("master:register:topic")
                                                                        .description("Đăng ký đề tài").module("MASTER")
                                                                        .build(),
                                                        Permission.builder().name("master:register:result:view")
                                                                        .description("Xem kết quả đăng ký")
                                                                        .module("MASTER").build(),
                                                        Permission.builder().name("master:adjust:advisor")
                                                                        .description("Yêu cầu thay đổi người hướng dẫn")
                                                                        .module("MASTER").build(),
                                                        Permission.builder().name("master:adjust:topic")
                                                                        .description("Yêu cầu thay đổi đề tài")
                                                                        .module("MASTER").build(),

                                                        /* end v2 */

                                                        // Sinh viên
                                                        Permission.builder().name("student:read")
                                                                        .description("Xem thông tin cá nhân")
                                                                        .module("STUDENT").build(),
                                                        Permission.builder().name("student:update")
                                                                        .description("Cập nhật thông tin cá nhân")
                                                                        .module("STUDENT").build(),
                                                        Permission.builder().name("student:register-advisor")
                                                                        .description("Đăng ký người hướng dẫn")
                                                                        .module("STUDENT").build(),
                                                        Permission.builder().name("student:register-topic")
                                                                        .description("Đăng ký đề tài").module("STUDENT")
                                                                        .build(),
                                                        Permission.builder().name("student:submit-outline")
                                                                        .description("Nộp đề cương").module("STUDENT")
                                                                        .build(),
                                                        Permission.builder().name("student:upload-documents")
                                                                        .description("Upload tài liệu minh chứng")
                                                                        .module("STUDENT").build(),
                                                        Permission.builder().name("student:submit-progress")
                                                                        .description("Nộp báo cáo tiến độ")
                                                                        .module("STUDENT").build(),
                                                        Permission.builder().name("student:register-defense")
                                                                        .description("Đăng ký bảo vệ").module("STUDENT")
                                                                        .build(),
                                                        Permission.builder().name("student:submit-application")
                                                                        .description("Gửi đơn từ").module("STUDENT")
                                                                        .build(),
                                                        Permission.builder().name("student:view-progress")
                                                                        .description("Xem tiến độ").module("STUDENT")
                                                                        .build(),
                                                        Permission.builder().name("student:view-notifications")
                                                                        .description("Xem thông báo").module("STUDENT")
                                                                        .build(),

                                                        // Giảng viên
                                                        Permission.builder().name("advisor:read")
                                                                        .description("Xem thông tin cá nhân")
                                                                        .module("ADVISOR").build(),
                                                        Permission.builder().name("advisor:view-students")
                                                                        .description("Xem danh sách học viên")
                                                                        .module("ADVISOR").build(),
                                                        Permission.builder().name("advisor:confirm-advising")
                                                                        .description("Xác nhận hướng dẫn")
                                                                        .module("ADVISOR").build(),
                                                        Permission.builder().name("advisor:comment-outline")
                                                                        .description("Nhận xét đề cương")
                                                                        .module("ADVISOR").build(),
                                                        Permission.builder().name("advisor:comment-progress")
                                                                        .description("Nhận xét tiến độ")
                                                                        .module("ADVISOR").build(),
                                                        Permission.builder().name("advisor:view-schedules")
                                                                        .description("Xem lịch bảo vệ")
                                                                        .module("ADVISOR").build(),

                                                        // Hội đồng
                                                        Permission.builder().name("council:review-outline")
                                                                        .description("Phản biện đề cương")
                                                                        .module("COUNCIL").build(),
                                                        Permission.builder().name("council:evaluate-defense")
                                                                        .description("Đánh giá bảo vệ")
                                                                        .module("COUNCIL").build(),
                                                        Permission.builder().name("council:enter-results")
                                                                        .description("Nhập kết quả bảo vệ ")
                                                                        .module("COUNCIL").build(),

                                                        // Khoa
                                                        Permission.builder().name("department:manage-students")
                                                                        .description("Quản lý học viên")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:assign-advisor")
                                                                        .description("Phân công người hướng dẫn")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:approve-advisor")
                                                                        .description("Duyệt người hướng dẫn")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:approve-topic")
                                                                        .description("Duyệt đề tài")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:approve-outline")
                                                                        .description("Duyệt đề cương")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:approve-defense")
                                                                        .description("Duyệt bảo vệ")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:manage-councils")
                                                                        .description("Quản lý hội đồng")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:schedule-defense")
                                                                        .description("Lên lịch bảo vệ")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:enter-results")
                                                                        .description("Nhập kết quả bảo vệ")
                                                                        .module("DEPARTMENT").build(),
                                                        Permission.builder().name("department:generate-reports")
                                                                        .description("Tạo báo cáo").module("DEPARTMENT")
                                                                        .build(),

                                                        // Viện SĐH
                                                        Permission.builder().name("institute:manage-students")
                                                                        .description("Quản lý học viên toàn trường")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:approve-councils")
                                                                        .description("Duyệt hội đồng")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:manage-defense")
                                                                        .description("Quản lý bảo vệ cấp Trường")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:enter-results")
                                                                        .description("Nhập kết quả cấp Trường")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:generate-reports")
                                                                        .description("Tạo báo cáo tổng hợp")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:import-data")
                                                                        .description("Import dữ liệu")
                                                                        .module("INSTITUTE").build(),
                                                        Permission.builder().name("institute:export-data")
                                                                        .description("Xuất dữ liệu").module("INSTITUTE")
                                                                        .build(),

                                                        // Hệ thống/Admin
                                                        Permission.builder().name("user:create")
                                                                        .description("Tạo người dùng").module("SYSTEM")
                                                                        .build(),
                                                        Permission.builder().name("user:read")
                                                                        .description("Xem thông tin người dùng")
                                                                        .module("SYSTEM").build(),
                                                        Permission.builder().name("user:update")
                                                                        .description("Cập nhật người dùng")
                                                                        .module("SYSTEM").build(),
                                                        Permission.builder().name("user:delete")
                                                                        .description("Xóa người dùng").module("SYSTEM")
                                                                        .build(),
                                                        Permission.builder().name("role:assign")
                                                                        .description("Gán vai trò").module("SYSTEM")
                                                                        .build(),
                                                        Permission.builder().name("permission:manage")
                                                                        .description("Quản lý quyền").module("SYSTEM")
                                                                        .build(),
                                                        Permission.builder().name("system:configure")
                                                                        .description("Cấu hình hệ thống")
                                                                        .module("SYSTEM").build(),
                                                        Permission.builder().name("system:backup")
                                                                        .description("Sao lưu dữ liệu").module("SYSTEM")
                                                                        .build()))
                                                        .then();
                                });
        }

        private Mono<Void> initializeRoles() {
                return roleRepository.count()
                                .flatMap(count -> {
                                        if (count > 0)
                                                return Mono.empty();
                                        System.out.println("No roles found, initializing with default roles...");
                                        return permissionRepository.findAll()
                                                        .map(Permission::getName)
                                                        .collectList()
                                                        .flatMap(permissionNames -> {
                                                                Set<String> allPermissions = new HashSet<>(
                                                                                permissionNames);
                                                                return roleRepository.saveAll(Set.of(
                                                                                Role.builder()
                                                                                                .name("STUDENT")
                                                                                                .description("Học viên")
                                                                                                .permissions(Set.of(
                                                                                                                "student:read",
                                                                                                                "student:update",
                                                                                                                "student:register-advisor",
                                                                                                                "student:register-topic",
                                                                                                                "student:submit-outline",
                                                                                                                "student:upload-documents",
                                                                                                                "student:submit-progress",
                                                                                                                "student:register-defense",
                                                                                                                "student:submit-application",
                                                                                                                "student:view-progress",
                                                                                                                "student:view-notifications"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("LECTURER_ADVISOR")
                                                                                                .description("Giảng viên hướng dẫn")
                                                                                                .permissions(Set.of(
                                                                                                                "advisor:read",
                                                                                                                "advisor:view-students",
                                                                                                                "advisor:confirm-advising",
                                                                                                                "advisor:comment-outline",
                                                                                                                "advisor:comment-progress",
                                                                                                                "advisor:view-schedules"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("LECTURER_REVIEWER")
                                                                                                .description("Giảng viên phản biện")
                                                                                                .permissions(Set.of(
                                                                                                                "advisor:read",
                                                                                                                "advisor:view-students",
                                                                                                                "council:review-outline",
                                                                                                                "council:evaluate-defense"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("LECTURER_SECRETARY")
                                                                                                .description("Thư ký hội đồng")
                                                                                                .permissions(Set.of(
                                                                                                                "advisor:read",
                                                                                                                "advisor:view-students",
                                                                                                                "council:review-outline",
                                                                                                                "council:enter-results",
                                                                                                                "advisor:view-schedules"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("LECTURER_PRESIDENT")
                                                                                                .description("Chủ tịch hội đồng")
                                                                                                .permissions(Set.of(
                                                                                                                "advisor:read",
                                                                                                                "advisor:view-students",
                                                                                                                "council:review-outline",
                                                                                                                "council:evaluate-defense",
                                                                                                                "council:enter-results"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("DEPARTMENT_STAFF")
                                                                                                .description("Giáo vụ khoa")
                                                                                                .permissions(Set.of(
                                                                                                                "department:manage-students",
                                                                                                                "department:assign-advisor",
                                                                                                                "department:approve-advisor",
                                                                                                                "department:approve-topic",
                                                                                                                "department:approve-outline",
                                                                                                                "department:approve-defense",
                                                                                                                "department:manage-councils",
                                                                                                                "department:schedule-defense",
                                                                                                                "department:enter-results",
                                                                                                                "department:generate-reports"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("HEAD_OF_DEPARTMENT")
                                                                                                .description("Trưởng khoa")
                                                                                                .permissions(Set.of(
                                                                                                                "department:manage-students",
                                                                                                                "department:assign-advisor",
                                                                                                                "department:approve-advisor",
                                                                                                                "department:approve-topic",
                                                                                                                "department:approve-outline",
                                                                                                                "department:approve-defense",
                                                                                                                "department:manage-councils",
                                                                                                                "department:schedule-defense",
                                                                                                                "department:enter-results",
                                                                                                                "department:generate-reports"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("POSTGRADUATE_STAFF")
                                                                                                .description("Giáo vụ sau đại học")
                                                                                                .permissions(Set.of(
                                                                                                                "institute:manage-students",
                                                                                                                "institute:approve-councils",
                                                                                                                "institute:manage-defense",
                                                                                                                "institute:enter-results",
                                                                                                                "institute:generate-reports",
                                                                                                                "institute:import-data",
                                                                                                                "institute:export-data"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("POSTGRADUATE_MANAGER")
                                                                                                .description("Trưởng phòng SĐH")
                                                                                                .permissions(Set.of(
                                                                                                                "institute:manage-students",
                                                                                                                "institute:approve-councils",
                                                                                                                "institute:manage-defense",
                                                                                                                "institute:enter-results",
                                                                                                                "institute:generate-reports",
                                                                                                                "institute:import-data",
                                                                                                                "institute:export-data"))
                                                                                                .build(),
                                                                                Role.builder()
                                                                                                .name("SUPER_ADMIN")
                                                                                                .description("Quản trị hệ thống")
                                                                                                .permissions(
                                                                                                                Set.of(
                                                                                                                                "student:read",
                                                                                                                                "student:update",
                                                                                                                                "student:register-advisor",
                                                                                                                                "student:register-topic",
                                                                                                                                "student:submit-outline",
                                                                                                                                "student:upload-documents",
                                                                                                                                "student:submit-progress",
                                                                                                                                "student:register-defense",
                                                                                                                                "student:submit-application",
                                                                                                                                "student:view-progress",
                                                                                                                                "student:view-notifications",
                                                                                                                                "advisor:read",
                                                                                                                                "advisor:view-students",
                                                                                                                                "advisor:confirm-advising",
                                                                                                                                "advisor:comment-outline",
                                                                                                                                "advisor:comment-progress",
                                                                                                                                "advisor:view-schedules",
                                                                                                                                "council:review-outline",
                                                                                                                                "council:evaluate-defense",
                                                                                                                                "council:enter-results",
                                                                                                                                "department:manage-students",
                                                                                                                                "department:assign-advisor",
                                                                                                                                "department:approve-advisor",
                                                                                                                                "department:approve-topic",
                                                                                                                                "department:approve-outline",
                                                                                                                                "department:approve-defense",
                                                                                                                                "department:manage-councils",
                                                                                                                                "department:schedule-defense",
                                                                                                                                "department:enter-results",
                                                                                                                                "department:generate-reports",
                                                                                                                                "institute:manage-students",
                                                                                                                                "institute:approve-councils",
                                                                                                                                "institute:manage-defense",
                                                                                                                                "institute:enter-results",
                                                                                                                                "institute:generate-reports",
                                                                                                                                "institute:import-data",
                                                                                                                                "institute:export-data"

                                                                                                                ))
                                                                                                .build()))
                                                                                .then();
                                                        });
                                });
        }

        private Mono<Void> initializeDefaultUsers() {
                Mono<Void> defaultAdmin = roleRepository.findByName("SUPER_ADMIN")
                                .switchIfEmpty(Mono.error(new RuntimeException("Role not found: SUPER_ADMIN")))
                                .then(roleRepository.findByName("POSTGRADUATE_STAFF"))
                                .switchIfEmpty(Mono.error(new RuntimeException("Role not found: POSTGRADUATE_STAFF")))
                                .then(userRepository.findByUsername("admin")
                                                .switchIfEmpty(userRepository.save(User.builder()
                                                                .username("admin")
                                                                .fullName("Administrator")
                                                                .password(passwordEncoder.encode("123456"))
                                                                .enabled(true)
                                                                .roles(Set.of("SUPER_ADMIN", "POSTGRADUATE_STAFF"))
                                                                .build()))
                                                .then());

                Mono<Void> defaultStudent = roleRepository.findByName("STUDENT")
                                .switchIfEmpty(Mono.error(new RuntimeException("Role not found: STUDENT")))
                                .then(userRepository.findByUsername("22734501")
                                                .switchIfEmpty(userRepository.save(User.builder()
                                                                .username("22734501")
                                                                .fullName("Phan Thá»‹ Äáº¡m HÆ°Æ¡ng")
                                                                .email("tantienquoc@gmail.com")
                                                                .dateOfBirth(LocalDate.of(1983, 11, 28))
                                                                .gender(false)
                                                                .enabled(true)
                                                                .password(passwordEncoder.encode("123456"))
                                                                .masterTrack(MasterTrack.APPLICATION)
                                                                .roles(Set.of("STUDENT"))
                                                                .build()))
                                                .then());

                return Mono.when(defaultAdmin, defaultStudent);
        }

        private Mono<Void> initializeUsers() {
                return userRepository.count()
                                .flatMap(count -> {
                                        if (count > 0)
                                                return Mono.empty();
                                        System.out.println("No users found, initializing with default users...");

                                        Mono<Role> superAdminMono = roleRepository.findByName("SUPER_ADMIN")
                                                        .switchIfEmpty(Mono.error(new RuntimeException(
                                                                        "Role not found: SUPER_ADMIN")));

                                        Mono<Role> masterStudentMono = roleRepository.findByName("STUDENT")
                                                        .switchIfEmpty(Mono.error(new RuntimeException(
                                                                        "Role not found: STUDENT")));

                                        return Mono.zip(superAdminMono, masterStudentMono)
                                                        .flatMap(tuple -> {
                                                                Role superAdminRole = tuple.getT1();
                                                                Role masterStudentRole = tuple.getT2();

                                                                User user = User.builder()
                                                                                .username("admin")
                                                                                .fullName("Administrator")
                                                                                .password(passwordEncoder
                                                                                                .encode("123456"))
                                                                                .enabled(true)
                                                                                .roles(Set.of("SUPER_ADMIN",
                                                                                                "POSTGRADUATE_STAFF"))
                                                                                .build();

                                                                User student = User.builder()
                                                                                .username("22734501")
                                                                                .fullName("Phan Thị Đạm Hương")
                                                                                .email("tantienquoc@gmail.com")
                                                                                .dateOfBirth(LocalDate.of(1983, 11, 28))
                                                                                .gender(false)
                                                                                .enabled(true)
                                                                                .password(passwordEncoder
                                                                                                .encode("123456"))
                                                                                .masterTrack(MasterTrack.APPLICATION)
                                                                                .roles(Set.of("STUDENT"))
                                                                                .build();

                                                                return userRepository.saveAll(Set.of(user, student))
                                                                                .then();
                                                        });
                                });
        }

        private Mono<Void> addRoleIfNotExists(String roleName, String description, Set<String> permissions) {
                return roleRepository.findByName(roleName)
                                .flatMap(existing -> {
                                        logger.info("Role {} already exists, skipping...", roleName);
                                        return Mono.<Void>empty();
                                })
                                .switchIfEmpty(
                                                roleRepository.save(
                                                                Role.builder()
                                                                                .name(roleName)
                                                                                .description(description)
                                                                                .permissions(permissions)
                                                                                .build())
                                                                .then());
        }
}
