package vn.iuh.fit.identity.services.impl;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.BulkStudentSaveException;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.LecturerService;
import vn.iuh.fit.identity.services.grpc.client.AcademicGrpcClientService;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.NameUtils;
import vn.iuh.grpc.AcademicHistoryCreateRequest;
import vn.iuh.grpc.FacultyFindByIdRequest;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.FacultyServiceGrpc;

import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LecturerServiceImpl implements LecturerService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final FacultyContextUtil facultyContextUtil;
    private final AcademicGrpcClientService academicGrpcClientService;
    
    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;
    
    @Override
    public Mono<Boolean> saveLecturers(List<ReqSaveLecturesDTO> request) {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        List<ErrorResponse.ErrorDetail> errorDetails = new ArrayList<>();

        for (ReqSaveLecturesDTO dto : request) {
            Set<ConstraintViolation<ReqSaveLecturesDTO>> violations = validator.validate(dto);
            for (ConstraintViolation<ReqSaveLecturesDTO> violation : violations) {
                String field = violation.getPropertyPath().toString();
                errorDetails.add(ErrorResponse.ErrorDetail.builder()
                        .field(field)
                        .message(violation.getMessage())
                        .build());
            }
        }

        Map<String, Long> usernameCount = request.stream()
                .collect(Collectors.groupingBy(ReqSaveLecturesDTO::getUsername, Collectors.counting()));
        usernameCount.forEach((username, count) -> {
            if (count > 1) {
                errorDetails.add(ErrorResponse.ErrorDetail.builder()
                        .field("username")
                        .message("[" + username + "] Username bị trùng trong danh sách import")
                        .build());
            }
        });

        if (!errorDetails.isEmpty()) {
            return Mono.error(new BulkStudentSaveException("Import thất bại vì dữ liệu không hợp lệ", errorDetails));
        }

        return Flux.fromIterable(request)
                .flatMap(req -> {
                    User user = userMapper.toUserSaveLecturesDTO(req);
                    user.setRoles(Set.of(Roles.LECTURER.toString()));
                    return userRepository.findByUsername(user.getUsername())
                            .hasElement()
                            .flatMap(exists -> {
                                if (exists) {
                                    errorDetails.add(ErrorResponse.ErrorDetail.builder()
                                            .field("username")
                                            .message("[" + user.getUsername() + "] Username đã tồn tại trong hệ thống")
                                            .build());
                                    return Mono.empty();
                                }

                                try {
                                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                                            .setId(user.getFacultyId())
                                            .build();
                                    FacultyFindByIdResponse facultyFindByIdResponse = facultyServiceStub
                                            .findById(facultyRequest);
                                    String facultyCode = facultyFindByIdResponse.getCode();
                                    int currentYear = Year.now().getValue();
                                    String password = "Iuh@" + facultyCode.toUpperCase() + currentYear;
                                    user.setPassword(passwordEncoder.encode(password));
                                    return userRepository.save(user);
                                } catch (Exception e) {
                                    errorDetails.add(ErrorResponse.ErrorDetail.builder()
                                            .field("username")
                                            .message("[" + user.getUsername() + "] Lỗi khi lưu: " + e.getMessage())
                                            .build());
                                    return Mono.empty();
                                }
                            });
                })
                .then(Mono.defer(() -> {
                    if (!errorDetails.isEmpty()) {
                        throw new BulkStudentSaveException("Import một số giảng viên thất bại", errorDetails);
                    }
                    return Mono.just(true);
                }));
    }

    @Override
    public Mono<ResAssignInstructorRoleToLecturerDTO> assignInstructorRoleToLecturer(String lecturerId) {
        return userRepository.findById(lecturerId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + lecturerId)))
                .flatMap(user -> {
                    if (user.getRoles().contains(Roles.INSTRUCTOR.toString())) {
                        return Mono
                                .error(new IllegalArgumentException("Người dùng đã có vai trò giảng viên hướng dẫn"));
                    }
                    user.getRoles().add(Roles.INSTRUCTOR.toString());

                    return userRepository.save(user);
                })
                .map(userMapper::toResAssignInstructorRoleToLecturerDTO);
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getByLecturer(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        Flux<User> users;
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                               normalizedUsername.contains(normalizedKeyword);
                        boolean matchesDegrees = user.getDegrees() != null && 
                                               user.getDegrees().stream()
                                                       .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                        return matchesKeyword && matchesDegrees;
                    });
        }
        else if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        return normalizedFullName.contains(normalizedKeyword) || 
                               normalizedUsername.contains(normalizedKeyword);
                    });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            users = userRepository.findAllByRolesAndFacultyIdAndDegreesContaining(
                    Roles.LECTURER.toString(), facultyId, degrees, sort);
        }
        else {
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort);
        }

        return users.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        return direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    }
                    return direction == Sort.Direction.ASC ? 
                        a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                        b.getFullName().compareToIgnoreCase(a.getFullName());
                });
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableLecturersForInstructor(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        Flux<User> users;
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        boolean notInstructor = !user.getRoles().contains(Roles.INSTRUCTOR.toString());
                        if (!notInstructor) return false;
                        
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                               normalizedUsername.contains(normalizedKeyword);
                        boolean matchesDegrees = user.getDegrees() != null && 
                                               user.getDegrees().stream()
                                                       .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                        return matchesKeyword && matchesDegrees;
                    });
        }
        else if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        boolean notInstructor = !user.getRoles().contains(Roles.INSTRUCTOR.toString());
                        if (!notInstructor) return false;
                        
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        return normalizedFullName.contains(normalizedKeyword) || 
                               normalizedUsername.contains(normalizedKeyword);
                    });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            users = userRepository.findAllByRolesAndFacultyIdAndDegreesContaining(
                    Roles.LECTURER.toString(), facultyId, degrees, sort)
                    .filter(user -> !user.getRoles().contains(Roles.INSTRUCTOR.toString()));
        }
        else {
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> !user.getRoles().contains(Roles.INSTRUCTOR.toString()));
        }

        return users.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        return direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    }
                    return direction == Sort.Direction.ASC ? 
                        a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                        b.getFullName().compareToIgnoreCase(a.getFullName());
                });
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAvailableLecturersForCommitteeMember(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        Flux<User> users;
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        boolean notCommitteeMember = user.getRoles() == null || !user.getRoles()
                                .contains(Roles.COMMITTEE_MEMBER.toString());
                        if (!notCommitteeMember) return false;
                        
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        boolean matchesKeyword = normalizedFullName.contains(normalizedKeyword) || 
                                               normalizedUsername.contains(normalizedKeyword);
                        boolean matchesDegrees = user.getDegrees() != null && 
                                               user.getDegrees().stream()
                                                       .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase()));
                        return matchesKeyword && matchesDegrees;
                    });
        }
        else if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> {
                        boolean notCommitteeMember = user.getRoles() == null || !user.getRoles()
                                .contains(Roles.COMMITTEE_MEMBER.toString());
                        if (!notCommitteeMember) return false;
                        
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        return normalizedFullName.contains(normalizedKeyword) || 
                               normalizedUsername.contains(normalizedKeyword);
                    });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            users = userRepository.findAllByRolesAndFacultyIdAndDegreesContaining(
                    Roles.LECTURER.toString(), facultyId, degrees, sort)
                    .filter(user -> user.getRoles() == null || !user.getRoles()
                            .contains(Roles.COMMITTEE_MEMBER.toString()));
        }
        else {
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> user.getRoles() == null || !user.getRoles()
                            .contains(Roles.COMMITTEE_MEMBER.toString()));
        }

        return users.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        return direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    }
                    return direction == Sort.Direction.ASC ? 
                        a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                        b.getFullName().compareToIgnoreCase(a.getFullName());
                });
    }

    @Override
    public Mono<ResInstructorByIdDTO> getLecturerById(String lecturerId) {
        return userRepository.findById(lecturerId)
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()))
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy giảng viên với ID: " + lecturerId)))
                .map(userMapper::toResInstructorByIdDTO)
                .flatMap(dto -> {
                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                            .setId(dto.getFacultyId())
                            .build();
                    FacultyFindByIdResponse facultyResponse = facultyServiceStub.findById(facultyRequest);
                    dto.setFacultyName(facultyResponse.getName());
                    dto.setFacultyCode(facultyResponse.getCode());
                    return Mono.just(dto);
                });
    }

    @Override
    public Mono<User> createLecturer(ReqCreateInstructor reqCreateLecturer) {
        log.info("createLecturer called with username: {}, email: {}",
                reqCreateLecturer.getUsername(), reqCreateLecturer.getEmail());
        Mono<Boolean> usernameExists = userRepository.findByUsername(reqCreateLecturer.getUsername()).hasElement();
        Mono<Boolean> emailExists = userRepository.findByEmail(reqCreateLecturer.getEmail()).hasElement();

        return Mono.zip(usernameExists, emailExists)
                .flatMap(tuple -> {
                    boolean usernameTaken = tuple.getT1();
                    boolean emailTaken = tuple.getT2();

                    if (usernameTaken) {
                        return Mono.error(new UserNotFoundException(
                                "Người dùng đã tồn tại với username: " + reqCreateLecturer.getUsername()));
                    }

                    if (emailTaken) {
                        return Mono.error(new UserNotFoundException(
                                "Người dùng đã tồn tại với email: " + reqCreateLecturer.getEmail()));
                    }

                    User user = userMapper.toUserCreateInstructor(reqCreateLecturer);
                    user.setRoles(Set.of(Roles.LECTURER.toString()));
                    user.setEnabled(true);

                    String rawPassword = "Iuh@" + reqCreateLecturer.getUsername() + Year.now().getValue();
                    user.setPassword(passwordEncoder.encode(rawPassword));

                    return userRepository.save(user);
                });
    }

    @Override
    public Mono<ResInstructorByIdDTO> updateLecturer(String lecturerId, ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO) {
        return userRepository.findById(lecturerId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(
                        "Không tìm thấy người dùng với ID: " + lecturerId)))
                .flatMap(existingUser -> {
                    Mono<User> emailCheckMono;

                    if (existingUser.getEmail() != null
                            && !existingUser.getEmail().equals(reqUpdateDetailsInstructorDTO.getEmail())) {
                        emailCheckMono = userRepository.findByEmail(reqUpdateDetailsInstructorDTO.getEmail())
                                .hasElement()
                                .flatMap(emailExists -> {
                                    if (emailExists.booleanValue()) {
                                        return Mono.error(new IllegalArgumentException(
                                                "Người dùng đã tồn tại với email: "
                                                        + reqUpdateDetailsInstructorDTO.getEmail()));
                                    }
                                    return Mono.just(existingUser);
                                });
                    } else {
                        emailCheckMono = Mono.just(existingUser);
                    }

                    return emailCheckMono.flatMap(user -> {
                        user.setEmail(reqUpdateDetailsInstructorDTO.getEmail());
                        user.setFullName(reqUpdateDetailsInstructorDTO.getFullName());
                        user.setPhoneNumber(reqUpdateDetailsInstructorDTO.getPhoneNumber());
                        if (reqUpdateDetailsInstructorDTO.getEnabled() != null) {
                            user.setEnabled(reqUpdateDetailsInstructorDTO.getEnabled());
                        }
                        user.setIsInternal(reqUpdateDetailsInstructorDTO.getIsInternal());
                        user.setFacultyId(reqUpdateDetailsInstructorDTO.getFacultyId());
                        if (reqUpdateDetailsInstructorDTO.getThesisWorkDirection() != null) {
                            String direction = reqUpdateDetailsInstructorDTO.getThesisWorkDirection().trim();
                            user.setThesisWorkDirection(direction.isEmpty() ? null : direction);
                        }

                        final List<AcademicDegree> currentDegrees = user.getDegrees();
                        final String currentOrganization = user.getOrganization();
                        final String currentPosition = user.getPosition();

                        final boolean willDegreesChange;
                        final boolean willOrganizationChange;
                        final boolean willPositionChange;

                        if (reqUpdateDetailsInstructorDTO.getAcademicDegrees() != null) {
                            willDegreesChange = !reqUpdateDetailsInstructorDTO.getAcademicDegrees()
                                    .equals(currentDegrees);
                            if (willDegreesChange) {
                                log.info("Degrees will change for lecturer {}: {} -> {}", 
                                    lecturerId, currentDegrees, reqUpdateDetailsInstructorDTO.getAcademicDegrees());
                            }
                        } else {
                            willDegreesChange = false;
                        }

                        if (reqUpdateDetailsInstructorDTO.getOrganization() != null) {
                            String currentOrg = currentOrganization != null ? currentOrganization : "";
                            String newOrg = reqUpdateDetailsInstructorDTO.getOrganization();
                            willOrganizationChange = !currentOrg.equals(newOrg);
                            if (willOrganizationChange) {
                                log.info("Organization will change for lecturer {}: '{}' -> '{}'", 
                                    lecturerId, currentOrg, newOrg);
                            }
                        } else {
                            willOrganizationChange = false;
                        }

                        if (reqUpdateDetailsInstructorDTO.getPosition() != null) {
                            String currentPos = currentPosition != null ? currentPosition : "";
                            String newPos = reqUpdateDetailsInstructorDTO.getPosition();
                            willPositionChange = !currentPos.equals(newPos);
                            if (willPositionChange) {
                                log.info("Position will change for lecturer {}: '{}' -> '{}'", 
                                    lecturerId, currentPos, newPos);
                            }
                        } else {
                            willPositionChange = false;
                        }

                        final boolean hasAcademicChanges = willDegreesChange || willOrganizationChange || willPositionChange;

                        if (reqUpdateDetailsInstructorDTO.getAcademicDegrees() != null) {
                            user.setDegrees(reqUpdateDetailsInstructorDTO.getAcademicDegrees());
                        }
                        if (reqUpdateDetailsInstructorDTO.getOrganization() != null) {
                            user.setOrganization(reqUpdateDetailsInstructorDTO.getOrganization());
                        }
                        if (reqUpdateDetailsInstructorDTO.getPosition() != null) {
                            user.setPosition(reqUpdateDetailsInstructorDTO.getPosition());
                        }

                        return userRepository.save(user)
                                .flatMap(updatedUser -> {
                                    if (hasAcademicChanges) {
                                        log.info("Creating academic history record for lecturer {} with PREVIOUS values. Changes: degrees={}, organization={}, position={}", 
                                            lecturerId, willDegreesChange, willOrganizationChange, willPositionChange);
                                        
                                        AcademicHistoryCreateRequest historyRequest = AcademicHistoryCreateRequest
                                                .newBuilder()
                                                .setUserId(updatedUser.getId())
                                                .setOrganization(currentOrganization != null ? currentOrganization : "")
                                                .setPosition(currentPosition != null ? currentPosition : "")
                                                .setEffectiveDate(Instant.now().toString())
                                                .addAllDegrees(currentDegrees != null 
                                                    ? currentDegrees.stream().map(Enum::name).toList() 
                                                    : List.of())
                                                .build();

                                        return academicGrpcClientService.createAcademicHistory(historyRequest)
                                                .doOnNext(response -> log.info(
                                                        "Created academic history with ID: {} containing previous values", response.getId()))
                                                .thenReturn(updatedUser);
                                    } else {
                                        log.info("No academic changes detected for lecturer {}", lecturerId);
                                        return Mono.just(updatedUser);
                                    }
                                });
                    });
                })
                .map(userMapper::toResInstructorByIdDTO);
    }
}

