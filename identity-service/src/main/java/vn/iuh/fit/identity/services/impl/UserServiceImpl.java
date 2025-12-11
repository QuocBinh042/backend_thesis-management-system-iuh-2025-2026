package vn.iuh.fit.identity.services.impl;

import com.mongodb.lang.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.*;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.*;
import vn.iuh.grpc.FacultyFindByIdRequest;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.FacultyServiceGrpc;
import vn.iuh.grpc.ClassGroupServiceGrpc;
import vn.iuh.grpc.ClassGroupFIndByIdRequest;
import vn.iuh.grpc.ClassGroupFindByIdResponse;

import javax.management.relation.RoleNotFoundException;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 2.0 - Refactored to use delegation pattern
 * @file UserServiceImpl.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 * 
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final StudentService studentService;
    private final InstructorService instructorService;
    private final LecturerService lecturerService;
    private final CommitteeMemberService committeeMemberService;

    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;
    
    @GrpcClient("thesis-service")
    private ClassGroupServiceGrpc.ClassGroupServiceBlockingStub classGroupServiceStub;

    @Override
    public Mono<User> getUserByUsernameReactive(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)));
    }

    @Override
    public Mono<ResUserByIdDTO> getUserById(String id) {
        log.info("Fetching user by ID: {}", id);

        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + id)))
                .map(userMapper::toResUserByIdDTO)
                .flatMap(dto -> {
                    // Enrich masterTrack from classgroup for STUDENT_MASTER if masterTrack is null
                    boolean isStudentMaster = dto.getRoles() != null && 
                            dto.getRoles().stream()
                                    .anyMatch(role -> "STUDENT_MASTER".equalsIgnoreCase(role));
                    
                    if (isStudentMaster && dto.getMasterTrack() == null && dto.getClassGroupId() != null && !dto.getClassGroupId().isBlank()) {
                        log.info("User {} is STUDENT_MASTER with null masterTrack, fetching from classgroup: {}", id, dto.getClassGroupId());
                        
                        ClassGroupFIndByIdRequest classGroupRequest = ClassGroupFIndByIdRequest.newBuilder()
                                .setId(dto.getClassGroupId())
                                .build();
                        
                        return Mono.fromCallable(() -> classGroupServiceStub.findById(classGroupRequest))
                                .map(classGroupResponse -> {
                                    if (classGroupResponse != null && !classGroupResponse.getMasterTrack().isEmpty()) {
                                        try {
                                            vn.iuh.fit.identity.constants.MasterTrack masterTrack = 
                                                    vn.iuh.fit.identity.constants.MasterTrack.valueOf(classGroupResponse.getMasterTrack());
                                            dto.setMasterTrack(masterTrack);
                                            log.info("Set masterTrack from classgroup for user {}: {}", id, masterTrack);
                                        } catch (IllegalArgumentException e) {
                                            log.warn("Invalid masterTrack value from classgroup for user {}: {}", id, classGroupResponse.getMasterTrack());
                                        }
                                    }
                                    return dto;
                                })
                                .onErrorResume(error -> {
                                    log.warn("Failed to fetch classgroup for user {}: {}", id, error.getMessage());
                                    return Mono.just(dto);
                                });
                    }
                    return Mono.just(dto);
                })
                .flatMap(dto -> roleRepository.findAllByNameIn(dto.getRoles())
                        .collectList()
                        .map(roles -> {
                            Set<String> permissionNames = roles.stream()
                                    .flatMap(role -> role.getPermissions().stream())
                                    .map(String::toUpperCase)
                                    .collect(Collectors.toSet());

                            Set<String> roleNames = dto.getRoles().stream()
                                    .map(String::toUpperCase)
                                    .collect(Collectors.toSet());

                            dto.setPermissions(permissionNames);
                            dto.setRoles(roleNames);

                            return dto;
                        }));
    }

    @Override
    public Mono<ResUserByIdDTO> findByIdAnyRole(String id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + id)))
                .map(userMapper::toResUserByIdDTO)
                .flatMap(dto -> {
                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                            .setId(dto.getFacultyId())
                            .build();
                    FacultyFindByIdResponse facultyFindByIdResponse = facultyServiceStub.findById(facultyRequest);
                    dto.setFacultyName(facultyFindByIdResponse.getName());
                    return Mono.just(dto);
                });
    }

    @Override
    public Flux<ResUserByIdDTO> getAllUsers(String sortBy, Direction direction, String role, String keyword) {
        return roleRepository.findAll()
                .collectList()
                .flatMapMany(allRoles -> {
                    Flux<User> users;
                    if (role != null && !role.isEmpty()) {
                        users = userRepository.findAllByRolesContaining(role.toUpperCase(), Sort.by(direction, sortBy));
                    } else {
                        users = userRepository.findAll(Sort.by(direction, sortBy));
                    }
                    
                    if (keyword != null && !keyword.trim().isEmpty()) {
                        String normalizedKeyword = keyword.toLowerCase().trim();
                        users = users.filter(user -> {
                            String fullName = user.getFullName() != null ? user.getFullName().toLowerCase() : "";
                            String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
                            return fullName.contains(normalizedKeyword) || username.contains(normalizedKeyword);
                        });
                    }
                    
                    return users.map(user -> {
                        ResUserByIdDTO dto = userMapper.toResUserByIdDTO(user);

                        Set<String> userRoles = dto.getRoles() != null ? dto.getRoles() : Collections.emptySet();

                        Set<String> permissionNames = allRoles.stream()
                                .filter(r -> userRoles.contains(r.getName()))
                                .flatMap(r -> r.getPermissions().stream())
                                .map(String::toUpperCase)
                                .collect(Collectors.toSet());

                        Set<String> roleNames = userRoles.stream()
                                .map(String::toUpperCase)
                                .collect(Collectors.toSet());

                        dto.setPermissions(permissionNames);
                        dto.setRoles(roleNames);
                        return dto;
                    });
                });
    }

    @Override
    public Mono<ResUserByIdDTO> updateUser(String userId, ReqUpdateUserDTO reqUpdateUserDTO) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + userId)))
                .flatMap(existingUser -> {
                    if (reqUpdateUserDTO.getRoleName() != null && !reqUpdateUserDTO.getRoleName().isEmpty()) {
                        Set<String> newRoles = new HashSet<>(reqUpdateUserDTO.getRoleName());
                        existingUser.setRoles(newRoles);
                    }

                    return userRepository.save(existingUser);
                })
                .map(userMapper::toResUserByIdDTO)
                .flatMap(dto -> roleRepository.findAllByNameIn(dto.getRoles())
                        .collectList()
                        .map(roles -> {
                            Set<String> permissionNames = roles.stream()
                                    .flatMap(role -> role.getPermissions().stream())
                                    .map(String::toUpperCase)
                                    .collect(Collectors.toSet());

                            Set<String> roleNames = dto.getRoles().stream()
                                    .map(String::toUpperCase)
                                    .collect(Collectors.toSet());

                            dto.setPermissions(permissionNames);
                            dto.setRoles(roleNames);
                            return dto;
                        }));
    }

    @Override
    public Mono<User> removeRoleFromUser(String userId, String roleName) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + userId)))
                .flatMap(user -> {
                    boolean removed = user.getRoles().removeIf(role -> role.equalsIgnoreCase(roleName));
                    if (!removed) {
                        return Mono.error(new RoleNotFoundException("User không có role: " + roleName));
                    }
                    return userRepository.save(user);
                });
    }

    @Override
    public Mono<Void> deleteUserById(String userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + userId)))
                .flatMap(user -> userRepository.deleteById(userId))
                .then();
    }

    @Override
    public Flux<ResCreateAccountDepartmentDTO> createAccountDepartment(
            ReqCreateAccountDepartmentDTO reqCreateAccountDepartmentDTOList) {
        String yy = String.valueOf(Year.now().getValue()).substring(2);
        int hash = Math.abs(reqCreateAccountDepartmentDTOList.getFacultyId().hashCode()) % 100;

        FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                .setId(reqCreateAccountDepartmentDTOList.getFacultyId())
                .build();

        FacultyFindByIdResponse facultyFindByIdResponse = facultyServiceStub.findById(facultyRequest);

        String facultyCode = facultyFindByIdResponse.getCode();
        int fullYear = Year.now().getValue();
        String rawPassword = "Iuh@" + facultyCode.toUpperCase() + fullYear;
        String encodedPassword = passwordEncoder.encode(rawPassword);
        int quantity = reqCreateAccountDepartmentDTOList.getQuantity();
        List<ResCreateAccountDepartmentDTO> accountList = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            int randomNumber = (int) (Math.random() * 1000);
            String fourDigit = String.format("%04d", randomNumber);
            String username = yy + hash + fourDigit;
            accountList.add(ResCreateAccountDepartmentDTO.builder()
                    .username(username)
                    .facultyId(reqCreateAccountDepartmentDTOList.getFacultyId())
                    .build());
        }
        return Flux.fromIterable(accountList)
                .flatMap(account -> {
                    User user = User.builder()
                            .username(account.getUsername())
                            .fullName(facultyFindByIdResponse.getCode().toUpperCase())
                            .password(encodedPassword)
                            .facultyId(reqCreateAccountDepartmentDTOList.getFacultyId())
                            .roles(Set.of(Roles.DEPARTMENT_STAFF.toString()))
                            .enabled(false)
                            .build();

                    return userRepository.findByUsername(user.getUsername())
                            .hasElement()
                            .flatMap(exists -> {
                                if (exists) {
                                    log.warn("Username already exists: {}", user.getUsername());
                                    return Mono.error(new UserNotFoundException(
                                            "Người dùng đã tồn tại với username: " + user.getUsername()));
                                }
                                return userRepository.save(user).thenReturn(account);
                            });
                });
    }

    @Override
    public Mono<Boolean> checkUsersExistByCohortId(String cohortId) {
        log.info("Checking if users exist with cohortId: {}", cohortId);
        return userRepository.existsByCohortId(cohortId)
                .doOnNext(exists -> log.info("Users exist with cohortId {}: {}", cohortId, exists))
                .doOnError(error -> log.error("Error checking users by cohortId {}: {}", cohortId, error.getMessage()));
    }

    @Override
    public Mono<Boolean> checkUsersExistByMajorId(String majorId) {
        log.info("Checking if users exist with majorId: {}", majorId);
        return userRepository.existsByMajorId(majorId)
                .doOnNext(exists -> log.info("Users exist with majorId {}: {}", majorId, exists))
                .doOnError(error -> log.error("Error checking users by majorId {}: {}", majorId, error.getMessage()));
    }

    @Override
    public Mono<Boolean> checkUsersExistByFacultyId(String facultyId) {
        log.info("Checking if users exist with facultyId: {}", facultyId);
        return userRepository.existsByFacultyId(facultyId)
                .doOnNext(exists -> log.info("Users exist with facultyId {}: {}", facultyId, exists))
                .doOnError(
                        error -> log.error("Error checking users by facultyId {}: {}", facultyId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByCohortAndMajor(String cohortId, String majorId) {
        log.info("Getting student IDs by cohortId={}, majorId={}", cohortId, majorId);

        return userRepository.findByCohortIdAndMajorId(cohortId, majorId)
                .map(User::getId)
                .collectList()
                .doOnNext(
                        ids -> log.info("Found {} students for cohortId={}, majorId={}", ids.size(), cohortId, majorId))
                .doOnError(error -> log.error("Error getting students by cohortId={}, majorId={}: {}",
                        cohortId, majorId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByFaculty(String facultyId) {
        log.info("Getting student IDs by facultyId={}", facultyId);
        return userRepository.findByFacultyId(facultyId)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for facultyId={}", ids.size(), facultyId))
                .doOnError(error -> log.error("Error getting students by facultyId={}: {}", facultyId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByMajor(String majorId) {
        log.info("Getting student IDs by majorId={}", majorId);
        return userRepository.findByMajorId(majorId)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for majorId={}", ids.size(), majorId))
                .doOnError(error -> log.error("Error getting students by majorId={}: {}", majorId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByCohort(String cohortId) {
        log.info("Getting student IDs by cohortId={}", cohortId);
        return userRepository.findByCohortId(cohortId)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for cohortId={}", ids.size(), cohortId))
                .doOnError(error -> log.error("Error getting students by cohortId={}: {}", cohortId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByClassGroup(String classGroupId) {
        log.info("Getting student IDs by classGroupId={}", classGroupId);
        return userRepository.findByClassGroupId(classGroupId)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for classGroupId={}", ids.size(), classGroupId))
                .doOnError(error -> log.error("Error getting students by classGroupId={}: {}", classGroupId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getAllStudentIds() {
        log.info("Getting all student IDs");
        // Use role filter if available; fallback to all users with cohortId present
        return userRepository.findAllByRolesContaining("STUDENT")
                .map(User::getId)
                .switchIfEmpty(userRepository.findAll()
                        .filter(u -> u.getCohortId() != null)
                        .map(User::getId))
                .collectList()
                .doOnNext(ids -> log.info("Found {} students in total", ids.size()))
                .doOnError(error -> log.error("Error getting all student IDs: {}", error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByDegreeLevel(String degreeLevel) {
        log.info("Getting student IDs by degreeLevel={}", degreeLevel);
        String role = "STUDENT_" + degreeLevel.toUpperCase();
        return userRepository.findAllByRolesContaining(role)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for degreeLevel={}", ids.size(), degreeLevel))
                .doOnError(error -> log.error("Error getting students by degreeLevel={}: {}", degreeLevel, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByMasterTrack(String masterTrack) {
        log.info("Getting student IDs by masterTrack={}", masterTrack);
        try {
            vn.iuh.fit.identity.constants.MasterTrack track = vn.iuh.fit.identity.constants.MasterTrack.valueOf(masterTrack.toUpperCase());
            return userRepository.findAllByRolesContaining("STUDENT_MASTER")
                    .filter(u -> u.getMasterTrack() != null && u.getMasterTrack().equals(track))
                    .map(User::getId)
                    .collectList()
                    .doOnNext(ids -> log.info("Found {} students for masterTrack={}", ids.size(), masterTrack))
                    .doOnError(error -> log.error("Error getting students by masterTrack={}: {}", masterTrack, error.getMessage()));
        } catch (IllegalArgumentException e) {
            log.error("Invalid masterTrack value: {}", masterTrack);
            return Mono.just(Collections.emptyList());
        }
    }

    @Override
    public Mono<List<String>> getStudentIdsByDegreeLevelAndMasterTrack(String degreeLevel, String masterTrack) {
        log.info("Getting student IDs by degreeLevel={}, masterTrack={}", degreeLevel, masterTrack);
        if (!"MASTER".equalsIgnoreCase(degreeLevel)) {
            log.warn("masterTrack filter is only applicable for MASTER degree level");
            return getStudentIdsByDegreeLevel(degreeLevel);
        }
        try {
            vn.iuh.fit.identity.constants.MasterTrack track = vn.iuh.fit.identity.constants.MasterTrack.valueOf(masterTrack.toUpperCase());
            return userRepository.findAllByRolesContaining("STUDENT_MASTER")
                    .filter(u -> u.getMasterTrack() != null && u.getMasterTrack().equals(track))
                    .map(User::getId)
                    .collectList()
                    .doOnNext(ids -> log.info("Found {} students for degreeLevel={}, masterTrack={}", ids.size(), degreeLevel, masterTrack))
                    .doOnError(error -> log.error("Error getting students by degreeLevel={}, masterTrack={}: {}", degreeLevel, masterTrack, error.getMessage()));
        } catch (IllegalArgumentException e) {
            log.error("Invalid masterTrack value: {}", masterTrack);
            return Mono.just(Collections.emptyList());
        }
    }

    @Override
    public Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto) {
        return studentService.saveStudent(reqCreateUserDto);
    }

    @Override
    public Mono<Boolean> saveStudents(List<ReqSaveStudentsDTO> reqList) {
        return studentService.saveStudents(reqList);
    }

    @Override
    public Flux<ResStudentDTO> getAllStudents(String sortBy, Sort.Direction direction) {
        return studentService.getAllStudents(sortBy, direction);
    }

    @Override
    public Mono<PaginationResponse<ResStudentDTO>> filterUsers(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size) {
        return studentService.filterStudents(filters, sortBy, direction, page, size);
    }

    @Override
    public Mono<ResStudentFindByIdDTO> updateStudent(String studentId, ReqCreateUserDto reqUpdateStudentDto) {
        return studentService.updateStudent(studentId, reqUpdateStudentDto);
    }

    @Override
    public Mono<ResStudentFindByIdDTO> getStudentById(String id) {
        return studentService.getStudentById(id);
    }

    @Override
    public Mono<Boolean> saveInstructors(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS) {
        return instructorService.saveInstructors(reqSaveInstructorsDTOS);
    }

    @Override
    public Mono<Boolean> saveCommitteeMembers(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS) {
        return instructorService.saveCommitteeMembers(reqSaveInstructorsDTOS);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAllInstructors(String sortBy, Sort.Direction direction,
            @Nullable String facultyId) {
        return instructorService.getAllInstructors(sortBy, direction, facultyId);
    }

    @Override
    public Mono<PaginationResponse<ResGetAllInstructorsDTO>> filterInstructors(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size) {
        return instructorService.filterInstructors(filters, sortBy, direction, page, size);
    }

    @Override
    public Mono<List<String>> findExistingUserIds(List<String> ids) {
        return instructorService.findExistingUserIds(ids);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAllInstructorsRegistrationPeriod(@Nullable String facultyId) {
        return instructorService.getAllInstructorsRegistrationPeriod(facultyId);
    }

    @Override
    public Mono<ResUserFindByIdDTO> findById(String id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy giảng viên với ID: " + id)))
                .map(userMapper::toResUserFindByIdDTO)
                .flatMap(dto -> Mono.fromCallable(() -> {
                            FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                                    .setId(dto.getFacultyId())
                                    .build();
                            return facultyServiceStub.findById(facultyRequest);
                        })
                        .map(faculty -> {
                            dto.setFacultyName(faculty.getName());
                            dto.setFacultyCode(faculty.getCode());
                            return dto;
                        })
                        .onErrorResume(e -> {
                            log.warn("Faculty service unavailable for id {}: {}", dto.getFacultyId(), e.getMessage());
                            return Mono.just(dto);
                        }));
    }

    @Override
    public Mono<Boolean> incrementInstructorStudentCount(String instructorId, double addValue, boolean isDoctoral) {
        return instructorService.incrementInstructorStudentCount(instructorId, addValue, isDoctoral);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getInstructorsNotInRegistrationPeriod(
            String periodId,
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size,
            String keyword,
            String degrees) {
        return instructorService.getInstructorsNotInRegistrationPeriod(
                periodId, facultyId, sortBy, direction, page, size, keyword, degrees);
    }

    @Override
    public Mono<User> createInstructor(ReqCreateInstructor reqCreateInstructor) {
        return instructorService.createInstructor(reqCreateInstructor);
    }

    @Override
    public Mono<User> createCommitteeMember(ReqCreateInstructor reqCreateInstructor) {
        return instructorService.createCommitteeMember(reqCreateInstructor);
    }

    @Override
    public Mono<User> createExternalInstructor(ReqCreateInstructor reqCreateInstructor) {
        return instructorService.createExternalInstructor(reqCreateInstructor);
    }

    @Override
    public Mono<ResInstructorByIdDTO> getInstructorById(String instructorId) {
        return instructorService.getInstructorById(instructorId);
    }

    @Override
    public Mono<ResInstructorByIdDTO> updateInstructor(String instructorId,
            ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO) {
        return instructorService.updateInstructor(instructorId, reqUpdateDetailsInstructorDTO);
    }

    @Override
    public Mono<ResInstructorByIdDTO> updateDegreesInstructor(String instructorId,
            ReqUpdateDegreesInstructorDTO reqUpdateDegreesInstructorDTO) {
        return instructorService.updateDegreesInstructor(instructorId, reqUpdateDegreesInstructorDTO);
    }

    @Override
    public Mono<Boolean> saveLecturers(List<ReqSaveLecturesDTO> request) {
        return lecturerService.saveLecturers(request);
    }

    @Override
    public Mono<ResAssignInstructorRoleToLecturerDTO> assignInstructorRoleToLecturer(String lecturerId) {
        return lecturerService.assignInstructorRoleToLecturer(lecturerId);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getByLecturer(
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return lecturerService.getByLecturer(facultyId, sortBy, direction, keyword, degrees);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableLecturersForInstructor(
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return lecturerService.getAvailableLecturersForInstructor(facultyId, sortBy, direction, keyword, degrees);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableLecturersForCommitteeMember(
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return lecturerService.getAvailableLecturersForCommitteeMember(facultyId, sortBy, direction, keyword, degrees);
    }

    @Override
    public Mono<ResInstructorByIdDTO> getLecturerById(String lecturerId) {
        return lecturerService.getLecturerById(lecturerId);
    }

    @Override
    public Mono<User> createLecturer(ReqCreateInstructor reqCreateLecturer) {
        return lecturerService.createLecturer(reqCreateLecturer);
    }

    @Override
    public Mono<ResInstructorByIdDTO> updateLecturer(String lecturerId,
            ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO) {
        return lecturerService.updateLecturer(lecturerId, reqUpdateDetailsInstructorDTO);
    }

    @Override
    public Mono<ResInstructorByIdDTO> getCommitteeMemberById(String committeeMemberId) {
        return committeeMemberService.getCommitteeMemberById(committeeMemberId);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getCommitteeMembers(
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return committeeMemberService.getCommitteeMembers(facultyId, sortBy, direction, keyword, degrees);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableCommitteeMembersByFaculty(
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return committeeMemberService.getAvailableCommitteeMembersByFaculty(facultyId, sortBy, direction, keyword,
                degrees);
    }

    @Override
    public Flux<ResCommitteeMemberDTO> getAvailableCommitteeMembers(
            String facultyId,
            String committeeId,
            String sortBy,
            Sort.Direction direction,
            String keyword,
            String degrees) {
        return committeeMemberService.getAvailableCommitteeMembers(facultyId, committeeId, sortBy, direction, keyword,
                degrees);
    }

    @Override
    public Mono<Boolean> updateCommitteeMemberStatus(ReqUpdateCommitteeMemberDTO request) {
        return committeeMemberService.updateCommitteeMemberStatus(request);
    }

    @Override
    public Mono<ResUserByEmailDTO> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(user -> ResUserByEmailDTO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .build());
    }
}
