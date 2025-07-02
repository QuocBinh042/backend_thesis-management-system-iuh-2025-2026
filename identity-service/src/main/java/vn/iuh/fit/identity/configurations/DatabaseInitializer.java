//package vn.iuh.fit.identity.configurations;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//import vn.iuh.fit.identity.constants.ProgramEnum;
//import vn.iuh.fit.identity.domain.Permission;
//import vn.iuh.fit.identity.domain.Role;
//import vn.iuh.fit.identity.domain.User;
//import vn.iuh.fit.identity.repositories.PermissionRepository;
//import vn.iuh.fit.identity.repositories.RoleRepository;
//import vn.iuh.fit.identity.repositories.UserRepository;
//
//import java.time.LocalDate;
//import java.util.HashSet;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class DatabaseInitializer implements CommandLineRunner {
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final RoleRepository roleRepository;
//    private final PermissionRepository permissionRepository;
//
//    @Override
//    public void run(String... args) throws Exception {
//        System.out.println("Initializing database...");
//        initializeRoles()
//                .then(initializeUsers())
//                .then(initializePermissions())
//                .subscribe(
//                        null,
//                        error -> System.err.println("Initialization error: " + error.getMessage()),
//                        () -> System.out.println("Database initialization completed.")
//                );
//
/// /        long countUsers = userRepository.count();
/// /        long countRoles = roleRepository.count();
/// /        long countPermissions = permissionRepository.count();
//
////        if (countPermissions == 0) {
////            permissionRepository.saveAll(Set.of(
////                    // Học viên
////                    Permission.builder().name("student:read").description("Xem thông tin cá nhân").build(),
////                    Permission.builder().name("student:update").description("Cập nhật thông tin cá nhân").build(),
////                    Permission.builder().name("student:register-advisor").description("Đăng ký người hướng dẫn").build(),
////                    Permission.builder().name("student:register-topic").description("Đăng ký đề tài").build(),
////                    Permission.builder().name("student:submit-outline").description("Nộp đề cương").build(),
////                    Permission.builder().name("student:upload-documents").description("Upload tài liệu minh chứng").build(),
////                    Permission.builder().name("student:submit-progress").description("Nộp báo cáo tiến độ").build(),
////                    Permission.builder().name("student:register-defense").description("Đăng ký bảo vệ").build(),
////                    Permission.builder().name("student:submit-application").description("Gửi đơn từ").build(),
////                    Permission.builder().name("student:view-progress").description("Xem tiến độ").build(),
////                    Permission.builder().name("student:view-notifications").description("Xem thông báo").build(),
////
////                    // Giảng viên
////                    Permission.builder().name("advisor:read").description("Xem thông tin cá nhân").build(),
////                    Permission.builder().name("advisor:view-students").description("Xem danh sách học viên").build(),
////                    Permission.builder().name("advisor:confirm-advising").description("Xác nhận hướng dẫn").build(),
////                    Permission.builder().name("advisor:comment-outline").description("Nhận xét đề cương").build(),
////                    Permission.builder().name("advisor:comment-progress").description("Nhận xét tiến độ").build(),
////                    Permission.builder().name("advisor:view-schedules").description("Xem lịch bảo vệ").build(),
////
////                    // Hội đồng
////                    Permission.builder().name("council:review-outline").description("Phản biện đề cương").build(),
////                    Permission.builder().name("council:evaluate-defense").description("Đánh giá bảo vệ").build(),
////                    Permission.builder().name("council:enter-results").description("Nhập kết quả bảo vệ").build(),
////
////                    // Khoa
////                    Permission.builder().name("department:manage-students").description("Quản lý học viên").build(),
////                    Permission.builder().name("department:assign-advisor").description("Phân công người hướng dẫn").build(),
////                    Permission.builder().name("department:approve-advisor").description("Duyệt người hướng dẫn").build(),
////                    Permission.builder().name("department:approve-topic").description("Duyệt đề tài").build(),
////                    Permission.builder().name("department:approve-outline").description("Duyệt đề cương").build(),
////                    Permission.builder().name("department:approve-defense").description("Duyệt bảo vệ").build(),
////                    Permission.builder().name("department:manage-councils").description("Quản lý hội đồng").build(),
////                    Permission.builder().name("department:schedule-defense").description("Lên lịch bảo vệ").build(),
////                    Permission.builder().name("department:enter-results").description("Nhập kết quả bảo vệ").build(),
////                    Permission.builder().name("department:generate-reports").description("Tạo báo cáo").build(),
////
////                    // Viện SĐH
////                    Permission.builder().name("institute:manage-students").description("Quản lý học viên toàn trường").build(),
////                    Permission.builder().name("institute:approve-councils").description("Duyệt hội đồng").build(),
////                    Permission.builder().name("institute:manage-defense").description("Quản lý bảo vệ cấp Trường").build(),
////                    Permission.builder().name("institute:enter-results").description("Nhập kết quả cấp Trường").build(),
////                    Permission.builder().name("institute:generate-reports").description("Tạo báo cáo tổng hợp").build(),
////                    Permission.builder().name("institute:import-data").description("Import dữ liệu").build(),
////                    Permission.builder().name("institute:export-data").description("Xuất dữ liệu").build(),
////
////                    // Hệ thống/Admin
////                    Permission.builder().name("user:create").description("Tạo người dùng").build(),
////                    Permission.builder().name("user:read").description("Xem thông tin người dùng").build(),
////                    Permission.builder().name("user:update").description("Cập nhật người dùng").build(),
////                    Permission.builder().name("user:delete").description("Xóa người dùng").build(),
////                    Permission.builder().name("role:assign").description("Gán vai trò").build(),
////                    Permission.builder().name("permission:manage").description("Quản lý quyền").build(),
////                    Permission.builder().name("system:configure").description("Cấu hình hệ thống").build(),
////                    Permission.builder().name("system:backup").description("Sao lưu dữ liệu").build()
////            ));
////        }
////
////        if (countRoles == 0) {
////            Set<Permission> studentPerms = Set.of(
////                    permissionRepository.findByName("student:read").orElseThrow(() -> new RuntimeException("Permission not found: student:read")),
////                    permissionRepository.findByName("student:update").orElseThrow(() -> new RuntimeException("Permission not found: student:update")),
////                    permissionRepository.findByName("student:register-advisor").orElseThrow(() -> new RuntimeException("Permission not found: student:register-advisor")),
////                    permissionRepository.findByName("student:register-topic").orElseThrow(() -> new RuntimeException("Permission not found: student:register-topic")),
////                    permissionRepository.findByName("student:submit-outline").orElseThrow(() -> new RuntimeException("Permission not found: student:submit-outline")),
////                    permissionRepository.findByName("student:upload-documents").orElseThrow(() -> new RuntimeException("Permission not found: student:upload-documents")),
////                    permissionRepository.findByName("student:submit-progress").orElseThrow(() -> new RuntimeException("Permission not found: student:submit-progress")),
////                    permissionRepository.findByName("student:register-defense").orElseThrow(() -> new RuntimeException("Permission not found: student:register-defense")),
////                    permissionRepository.findByName("student:submit-application").orElseThrow(() -> new RuntimeException("Permission not found: student:submit-application")),
////                    permissionRepository.findByName("student:view-progress").orElseThrow(() -> new RuntimeException("Permission not found: student:view-progress")),
////                    permissionRepository.findByName("student:view-notifications").orElseThrow(() -> new RuntimeException("Permission not found: student:view-notifications"))
////            );
////
////            Set<Permission> advisorPerms = Set.of(
////                    permissionRepository.findByName("advisor:read").orElseThrow(() -> new RuntimeException("Permission not found: advisor:read")),
////                    permissionRepository.findByName("advisor:view-students").orElseThrow(() -> new RuntimeException("Permission not found: advisor:view-students")),
////                    permissionRepository.findByName("advisor:confirm-advising").orElseThrow(() -> new RuntimeException("Permission not found: advisor:confirm-advising")),
////                    permissionRepository.findByName("advisor:comment-outline").orElseThrow(() -> new RuntimeException("Permission not found: advisor:comment-outline")),
////                    permissionRepository.findByName("advisor:comment-progress").orElseThrow(() -> new RuntimeException("Permission not found: advisor:comment-progress")),
////                    permissionRepository.findByName("advisor:view-schedules").orElseThrow(() -> new RuntimeException("Permission not found: advisor:view-schedules"))
////            );
////
////            Set<Permission> reviewerPerms = Set.of(
////                    permissionRepository.findByName("council:review-outline").orElseThrow(() -> new RuntimeException("Permission not found: council:review-outline")),
////                    permissionRepository.findByName("council:evaluate-defense").orElseThrow(() -> new RuntimeException("Permission not found: council:evaluate-defense"))
////            );
////
////            Set<Permission> secretaryPerms = Set.of(
////                    permissionRepository.findByName("council:review-outline").orElseThrow(() -> new RuntimeException("Permission not found: council:review-outline")),
////                    permissionRepository.findByName("council:evaluate-defense").orElseThrow(() -> new RuntimeException("Permission not found: council:evaluate-defense")),
////                    permissionRepository.findByName("council:enter-results").orElseThrow(() -> new RuntimeException("Permission not found: council:enter-results"))
////            );
////
////            Set<Permission> departmentPerms = Set.of(
////                    permissionRepository.findByName("department:manage-students").orElseThrow(() -> new RuntimeException("Permission not found: department:manage-students")),
////                    permissionRepository.findByName("department:assign-advisor").orElseThrow(() -> new RuntimeException("Permission not found: department:assign-advisor")),
////                    permissionRepository.findByName("department:approve-advisor").orElseThrow(() -> new RuntimeException("Permission not found: department:approve-advisor")),
////                    permissionRepository.findByName("department:approve-topic").orElseThrow(() -> new RuntimeException("Permission not found: department:approve-topic")),
////                    permissionRepository.findByName("department:approve-outline").orElseThrow(() -> new RuntimeException("Permission not found: department:approve-outline")),
////                    permissionRepository.findByName("department:approve-defense").orElseThrow(() -> new RuntimeException("Permission not found: department:approve-defense")),
////                    permissionRepository.findByName("department:manage-councils").orElseThrow(() -> new RuntimeException("Permission not found: department:manage-councils")),
////                    permissionRepository.findByName("department:schedule-defense").orElseThrow(() -> new RuntimeException("Permission not found: department:schedule-defense")),
////                    permissionRepository.findByName("department:enter-results").orElseThrow(() -> new RuntimeException("Permission not found: department:enter-results")),
////                    permissionRepository.findByName("department:generate-reports").orElseThrow(() -> new RuntimeException("Permission not found: department:generate-reports"))
////            );
////
////            Set<Permission> institutePerms = Set.of(
////                    permissionRepository.findByName("institute:manage-students").orElseThrow(() -> new RuntimeException("Permission not found: institute:manage-students")),
////                    permissionRepository.findByName("institute:approve-councils").orElseThrow(() -> new RuntimeException("Permission not found: institute:approve-councils")),
////                    permissionRepository.findByName("institute:manage-defense").orElseThrow(() -> new RuntimeException("Permission not found: institute:manage-defense")),
////                    permissionRepository.findByName("institute:enter-results").orElseThrow(() -> new RuntimeException("Permission not found: institute:enter-results")),
////                    permissionRepository.findByName("institute:generate-reports").orElseThrow(() -> new RuntimeException("Permission not found: institute:generate-reports")),
////                    permissionRepository.findByName("institute:import-data").orElseThrow(() -> new RuntimeException("Permission not found: institute:import-data")),
////                    permissionRepository.findByName("institute:export-data").orElseThrow(() -> new RuntimeException("Permission not found: institute:export-data"))
////            );
////
////            Set<Permission> adminPerms = Set.of(
////                    permissionRepository.findByName("user:create").orElseThrow(() -> new RuntimeException("Permission not found: user:create")),
////                    permissionRepository.findByName("user:read").orElseThrow(() -> new RuntimeException("Permission not found: user:read")),
////                    permissionRepository.findByName("user:update").orElseThrow(() -> new RuntimeException("Permission not found: user:update")),
////                    permissionRepository.findByName("user:delete").orElseThrow(() -> new RuntimeException("Permission not found: user:delete")),
////                    permissionRepository.findByName("role:assign").orElseThrow(() -> new RuntimeException("Permission not found: role:assign")),
////                    permissionRepository.findByName("permission:manage").orElseThrow(() -> new RuntimeException("Permission not found: permission:manage")),
////                    permissionRepository.findByName("system:configure").orElseThrow(() -> new RuntimeException("Permission not found: system:configure")),
////                    permissionRepository.findByName("system:backup").orElseThrow(() -> new RuntimeException("Permission not found: system:backup"))
////            );
////
////            roleRepository.saveAll(Set.of(
////                    Role.builder().name("MASTER_STUDENT").description("Học viên cao học").permissions(studentPerms).build(),
////                    Role.builder().name("PHD_STUDENT").description("Nghiên cứu sinh tiến sĩ").permissions(studentPerms).build(),
////                    Role.builder().name("LECTURER_ADVISOR").description("Giảng viên hướng dẫn").permissions(advisorPerms).build(),
////                    Role.builder().name("LECTURER_REVIEWER").description("Giảng viên phản biện").permissions(reviewerPerms).build(),
////                    Role.builder().name("LECTURER_SECRETARY").description("Thư ký hội đồng").permissions(secretaryPerms).build(),
////                    Role.builder().name("LECTURER_PRESIDENT").description("Chủ tịch hội đồng").permissions(reviewerPerms).build(),
////                    Role.builder().name("DEPARTMENT_STAFF").description("Giáo vụ khoa").permissions(departmentPerms).build(),
////                    Role.builder().name("HEAD_OF_DEPARTMENT").description("Trưởng khoa").permissions(departmentPerms).build(),
////                    Role.builder().name("POSTGRADUATE_STAFF").description("Giáo vụ sau đại học").permissions(institutePerms).build(),
////                    Role.builder().name("POSTGRADUATE_MANAGER").description("Trưởng phòng SĐH").permissions(institutePerms).build(),
////                    Role.builder().name("SUPER_ADMIN").description("Quản trị hệ thống").permissions(adminPerms).build()
////            ));
////        }
////        if (countUsers == 0) {
////            Role masterStudentRole = roleRepository.findByName("MASTER_STUDENT")
////                    .orElseThrow(() -> new RuntimeException("Role not found: MASTER_STUDENT"));
////            Role phdStudentRole = roleRepository.findByName("PHD_STUDENT")
////                    .orElseThrow(() -> new RuntimeException("Role not found: PHD_STUDENT"));
////            Role advisorRole = roleRepository.findByName("LECTURER_ADVISOR")
////                    .orElseThrow(() -> new RuntimeException("Role not found: LECTURER_ADVISOR"));
////
////            userRepository.saveAll(Set.of(
////                    User.builder()
////                            .username("22734501")
////                            .fullName("Phan Thị Đạm Hương")
////                            .email("tantienquoc@gmail.com")
////                            .dateOfBirth(LocalDate.of(1983, 11, 28))
////                            .gender(false)
////                            .startDate(LocalDate.of(2022, 1, 1))
////                            .endDate(LocalDate.of(2024, 12, 31))
////                            .program(ProgramEnum.MASTER)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(masterStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("22734541")
////                            .fullName("Nguyễn Minh Long")
////                            .email("nm.long.0401@gmail.com")
////                            .dateOfBirth(LocalDate.of(1996, 8, 26))
////                            .gender(true) // Nam
////                            .startDate(LocalDate.of(2022, 1, 1))
////                            .endDate(LocalDate.of(2024, 12, 31))
////                            .program(ProgramEnum.MASTER)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(masterStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("22734431")
////                            .fullName("Lê Tấn Phú")
////                            .email("tanphubsn0602@gmail.com")
////                            .dateOfBirth(LocalDate.of(2000, 2, 6))
////                            .gender(true)
////                            .startDate(LocalDate.of(2022, 1, 1))
////                            .endDate(LocalDate.of(2024, 12, 31))
////                            .program(ProgramEnum.MASTER)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(masterStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("22734221")
////                            .fullName("Trịnh Xuân Thanh")
////                            .email("rongxanh2908@yahoo.com")
////                            .dateOfBirth(LocalDate.of(1986, 8, 29))
////                            .gender(true)
////                            .startDate(LocalDate.of(2022, 1, 1))
////                            .endDate(LocalDate.of(2024, 12, 31))
////                            .program(ProgramEnum.MASTER)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(masterStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("22733951")
////                            .fullName("Vũ Đức Tiến")
////                            .email("vuductien1983@gmail.com")
////                            .dateOfBirth(LocalDate.of(1983, 11, 28))
////                            .gender(true)
////                            .startDate(LocalDate.of(2022, 1, 1))
////                            .endDate(LocalDate.of(2024, 12, 31))
////                            .program(ProgramEnum.MASTER)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(masterStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build()
////            ));
////
////            userRepository.saveAll(Set.of(
////                    User.builder()
////                            .username("24003121")
////                            .fullName("Nguyễn Thị Phương Anh")
////                            .email("anhntp6302@gmail.com")
////                            .dateOfBirth(LocalDate.of(1989, 3, 6))
////                            .gender(false)
////                            .startDate(LocalDate.of(2024, 1, 1))
////                            .endDate(LocalDate.of(2027, 12, 31))
////                            .program(ProgramEnum.PHD)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(phdStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("24001461")
////                            .fullName("Phạm Hoàng Chí")
////                            .email("chiph.pctn@gmail.com")
////                            .dateOfBirth(LocalDate.of(1982, 6, 11))
////                            .gender(true) // Nam
////                            .startDate(LocalDate.of(2024, 1, 1))
////                            .endDate(LocalDate.of(2027, 12, 31))
////                            .program(ProgramEnum.PHD)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(phdStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("24003111")
////                            .fullName("Nguyễn Đức Đạt")
////                            .email("nguyenducdat71@gmail.com")
////                            .dateOfBirth(LocalDate.of(1996, 1, 7))
////                            .gender(true)
////                            .startDate(LocalDate.of(2024, 1, 1))
////                            .endDate(LocalDate.of(2027, 12, 31))
////                            .program(ProgramEnum.PHD)
////                            .major("Quản trị kinh doanh")
////                            .roles(Set.of(phdStudentRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build()
////            ));
////
////            userRepository.saveAll(Set.of(
////                    User.builder()
////                            .username("0199900137")
////                            .fullName("Nguyễn Thành Long")
////                            .email("nguyenthanhlong@iuh.edu.vn")
////                            .organization("Trường ĐH Công nghiệp Thành phố Hồ Chí Minh")
////                            .position("Trưởng khoa")
////                            .faculty("Quản trị kinh doanh")
////                            .academicTitle("Tiến sĩ")
////                            .supervisorQuota(5)
////                            .roles(Set.of(advisorRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("01028018")
////                            .fullName("Lưu Xuân Danh")
////                            .email("luuxuandanh@gmail.com")
////                            .organization("Trường ĐH Công nghiệp Thành phố Hồ Chí Minh")
////                            .position("Phụ trách sđh")
////                            .faculty("Quản trị kinh doanh")
////                            .academicTitle("Thạc sĩ")
////                            .supervisorQuota(3)
////                            .roles(Set.of(advisorRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build(),
////                    User.builder()
////                            .username("01019002")
////                            .fullName("Nguyễn Quốc Thắng")
////                            .email("nguyenquocthang@gmail.com")
////                            .organization("Trường ĐH Công nghiệp Thành phố Hồ Chí Minh")
////                            .position("Phụ trách sđh")
////                            .faculty("Công nghệ Hóa học")
////                            .academicTitle("Phó giáo sư, tiến sĩ")
////                            .supervisorQuota(5)
////                            .roles(Set.of(advisorRole))
////                            .password(passwordEncoder.encode("123456"))
////                            .enabled(true)
////                            .build()
////            ));
////        }
////        System.out.println("Database initialized with " + userRepository.count() + " users, " +
////                roleRepository.count() + " roles, and " + permissionRepository.count() + " permissions.");
////        System.out.println("Database initialization completed successfully.");
//    }
//
//
//    public Mono<Void> initializePermissions() {
//        return permissionRepository.count()
//                .flatMap(count -> {
//                    if (count > 0) return Mono.empty();
//                    System.out.println("No permissions found, initializing with default permissions...");
//
//                    return permissionRepository.saveAll(Set.of(
//                            // Sinh viên
//                            Permission.builder().name("student:read").description("Xem thông tin cá nhân").module("STUDENT").build(),
//                            Permission.builder().name("student:update").description("Cập nhật thông tin cá nhân").module("STUDENT").build(),
//                            Permission.builder().name("student:register-advisor").description("Đăng ký người hướng dẫn").module("STUDENT").build(),
//                            Permission.builder().name("student:register-topic").description("Đăng ký đề tài").module("STUDENT").build(),
//                            Permission.builder().name("student:submit-outline").description("Nộp đề cương").module("STUDENT").build(),
//                            Permission.builder().name("student:upload-documents").description("Upload tài liệu minh chứng").module("STUDENT").build(),
//                            Permission.builder().name("student:submit-progress").description("Nộp báo cáo tiến độ").module("STUDENT").build(),
//                            Permission.builder().name("student:register-defense").description("Đăng ký bảo vệ").module("STUDENT").build(),
//                            Permission.builder().name("student:submit-application").description("Gửi đơn từ").module("STUDENT").build(),
//                            Permission.builder().name("student:view-progress").description("Xem tiến độ").module("STUDENT").build(),
//                            Permission.builder().name("student:view-notifications").description("Xem thông báo").module("STUDENT").build(),
//
//                            // Giảng viên
//                            Permission.builder().name("advisor:read").description("Xem thông tin cá nhân").module("ADVISOR").build(),
//                            Permission.builder().name("advisor:view-students").description("Xem danh sách học viên").module("ADVISOR").build(),
//                            Permission.builder().name("advisor:confirm-advising").description("Xác nhận hướng dẫn").module("ADVISOR").build(),
//                            Permission.builder().name("advisor:comment-outline").description("Nhận xét đề cương").module("ADVISOR").build(),
//                            Permission.builder().name("advisor:comment-progress").description("Nhận xét tiến độ").module("ADVISOR").build(),
//                            Permission.builder().name("advisor:view-schedules").description("Xem lịch bảo vệ").module("ADVISOR").build(),
//
//                            // Hội đồng
//                            Permission.builder().name("council:review-outline").description("Phản biện đề cương").module("COUNCIL").build(),
//                            Permission.builder().name("council:evaluate-defense").description("Đánh giá bảo vệ").module("COUNCIL").build(),
//                            Permission.builder().name("council:enter-results").description("Nhập kết quả bảo vệ ").module("COUNCIL").build(),
//
//                            // Khoa
//                            Permission.builder().name("department:manage-students").description("Quản lý học viên").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:assign-advisor").description("Phân công người hướng dẫn").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:approve-advisor").description("Duyệt người hướng dẫn").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:approve-topic").description("Duyệt đề tài").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:approve-outline").description("Duyệt đề cương").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:approve-defense").description("Duyệt bảo vệ").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:manage-councils").description("Quản lý hội đồng").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:schedule-defense").description("Lên lịch bảo vệ").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:enter-results").description("Nhập kết quả bảo vệ").module("DEPARTMENT").build(),
//                            Permission.builder().name("department:generate-reports").description("Tạo báo cáo").module("DEPARTMENT").build(),
//
//                            // Viện SĐH
//                            Permission.builder().name("institute:manage-students").description("Quản lý học viên toàn trường").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:approve-councils").description("Duyệt hội đồng").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:manage-defense").description("Quản lý bảo vệ cấp Trường").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:enter-results").description("Nhập kết quả cấp Trường").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:generate-reports").description("Tạo báo cáo tổng hợp").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:import-data").description("Import dữ liệu").module("INSTITUTE").build(),
//                            Permission.builder().name("institute:export-data").description("Xuất dữ liệu").module("INSTITUTE").build(),
//
//                            // Hệ thống/Admin
//                            Permission.builder().name("user:create").description("Tạo người dùng").module("SYSTEM").build(),
//                            Permission.builder().name("user:read").description("Xem thông tin người dùng").module("SYSTEM").build(),
//                            Permission.builder().name("user:update").description("Cập nhật người dùng").module("SYSTEM").build(),
//                            Permission.builder().name("user:delete").description("Xóa người dùng").module("SYSTEM").build(),
//                            Permission.builder().name("role:assign").description("Gán vai trò").module("SYSTEM").build(),
//                            Permission.builder().name("permission:manage").description("Quản lý quyền").module("SYSTEM").build(),
//                            Permission.builder().name("system:configure").description("Cấu hình hệ thống").module("SYSTEM").build(),
//                            Permission.builder().name("system:backup").description("Sao lưu dữ liệu").module("SYSTEM").build()
//                    )).then();
//                });
//    }
//
//    private Mono<Void> initializeRoles() {
//        return roleRepository.count()
//                .flatMap(count -> {
//                    if (count > 0) return Mono.empty();
//                    System.out.println("No roles found, initializing with default roles...");
//                    return permissionRepository.findAll()
//                            .map(Permission::getName)
//                            .collectList()
//                            .flatMap(permissionNames -> {
//                                Set<String> allPermissions = new HashSet<>(permissionNames);
//                                return roleRepository.saveAll(Set.of(
//                                        Role.builder()
//                                                .name("STUDENT")
//                                                .description("Học viên")
//                                                .permissions(Set.of(
//                                                        "student:read", "student:update", "student:register-advisor",
//                                                        "student:register-topic", "student:submit-outline", "student:upload-documents",
//                                                        "student:submit-progress", "student:register-defense", "student:submit-application",
//                                                        "student:view-progress", "student:view-notifications"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("LECTURER_ADVISOR")
//                                                .description("Giảng viên hướng dẫn")
//                                                .permissions(Set.of(
//                                                        "advisor:read", "advisor:view-students", "advisor:confirm-advising",
//                                                        "advisor:comment-outline", "advisor:comment-progress", "advisor:view-schedules"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("LECTURER_REVIEWER")
//                                                .description("Giảng viên phản biện")
//                                                .permissions(Set.of(
//                                                        "advisor:read", "advisor:view-students", "council:review-outline",
//                                                        "council:evaluate-defense"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("LECTURER_SECRETARY")
//                                                .description("Thư ký hội đồng")
//                                                .permissions(Set.of(
//                                                        "advisor:read", "advisor:view-students", "council:review-outline",
//                                                        "council:enter-results", "advisor:view-schedules"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("LECTURER_PRESIDENT")
//                                                .description("Chủ tịch hội đồng")
//                                                .permissions(Set.of(
//                                                        "advisor:read", "advisor:view-students", "council:review-outline",
//                                                        "council:evaluate-defense", "council:enter-results"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("DEPARTMENT_STAFF")
//                                                .description("Giáo vụ khoa")
//                                                .permissions(Set.of(
//                                                        "department:manage-students", "department:assign-advisor", "department:approve-advisor",
//                                                        "department:approve-topic", "department:approve-outline", "department:approve-defense",
//                                                        "department:manage-councils", "department:schedule-defense", "department:enter-results",
//                                                        "department:generate-reports"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("HEAD_OF_DEPARTMENT")
//                                                .description("Trưởng khoa")
//                                                .permissions(Set.of(
//                                                        "department:manage-students", "department:assign-advisor", "department:approve-advisor",
//                                                        "department:approve-topic", "department:approve-outline", "department:approve-defense",
//                                                        "department:manage-councils", "department:schedule-defense", "department:enter-results",
//                                                        "department:generate-reports"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("POSTGRADUATE_STAFF")
//                                                .description("Giáo vụ sau đại học")
//                                                .permissions(Set.of(
//                                                        "institute:manage-students", "institute:approve-councils", "institute:manage-defense",
//                                                        "institute:enter-results", "institute:generate-reports", "institute:import-data",
//                                                        "institute:export-data"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("POSTGRADUATE_MANAGER")
//                                                .description("Trưởng phòng SĐH")
//                                                .permissions(Set.of(
//                                                        "institute:manage-students", "institute:approve-councils", "institute:manage-defense",
//                                                        "institute:enter-results", "institute:generate-reports", "institute:import-data",
//                                                        "institute:export-data"
//                                                ))
//                                                .build(),
//                                        Role.builder()
//                                                .name("SUPER_ADMIN")
//                                                .description("Quản trị hệ thống")
//                                                .permissions(
//                                                        Set.of(
//                                                                "student:read", "student:update", "student:register-advisor",
//                                                                "student:register-topic", "student:submit-outline", "student:upload-documents",
//                                                                "student:submit-progress", "student:register-defense", "student:submit-application",
//                                                                "student:view-progress", "student:view-notifications",
//                                                                "advisor:read", "advisor:view-students", "advisor:confirm-advising",
//                                                                "advisor:comment-outline", "advisor:comment-progress", "advisor:view-schedules",
//                                                                "council:review-outline",
//                                                                "council:evaluate-defense",
//                                                                "council:enter-results",
//                                                                "department:manage-students", "department:assign-advisor", "department:approve-advisor",
//                                                                "department:approve-topic", "department:approve-outline", "department:approve-defense",
//                                                                "department:manage-councils", "department:schedule-defense", "department:enter-results",
//                                                                "department:generate-reports",
//                                                                "institute:manage-students", "institute:approve-councils", "institute:manage-defense",
//                                                                "institute:enter-results", "institute:generate-reports", "institute:import-data",
//                                                                "institute:export-data"
//
//                                                        )
//                                                )
//                                                .build()
//                                )).then();
//                            });
//                });
//    }
//
//    private Mono<Void> initializeUsers() {
//        return userRepository.count()
//                .flatMap(count -> {
//                    if (count > 0) return Mono.empty();
//                    System.out.println("No users found, initializing with default users...");
//
//                    Mono<Role> superAdminMono = roleRepository.findByName("SUPER_ADMIN")
//                            .switchIfEmpty(Mono.error(new RuntimeException("Role not found: SUPER_ADMIN")));
//
//                    Mono<Role> masterStudentMono = roleRepository.findByName("STUDENT")
//                            .switchIfEmpty(Mono.error(new RuntimeException("Role not found: STUDENT")));
//
//                    return Mono.zip(superAdminMono, masterStudentMono)
//                            .flatMap(tuple -> {
//                                Role superAdminRole = tuple.getT1();
//                                Role masterStudentRole = tuple.getT2();
//
//                                User user = User.builder()
//                                        .username("admin")
//                                        .fullName("Administrator")
//                                        .password(passwordEncoder.encode("123456"))
//                                        .enabled(true)
//                                        .roles(Set.of("SUPER_ADMIN", "POSTGRADUATE_STAFF"))
//                                        .build();
//
//                                User student = User.builder()
//                                        .username("22734501")
//                                        .fullName("Phan Thị Đạm Hương")
//                                        .email("tantienquoc@gmail.com")
//                                        .dateOfBirth(LocalDate.of(1983, 11, 28))
//                                        .programId("68569e5bb8bb327dd2e277d1")
//                                        .gender(false)
//                                        .enabled(true)
//                                        .password(passwordEncoder.encode("123456"))
//                                        .roles(Set.of("STUDENT"))
//                                        .build();
//
//
//                                return userRepository.saveAll(Set.of(user, student))
//                                        .then();
//                            });
//                });
//    }
//
//
//}