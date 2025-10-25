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
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.response.ErrorResponse;
import vn.iuh.fit.identity.domain.response.ResAssignInstructorRoleToLecturerDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllInstructorsDTO;
import vn.iuh.fit.identity.exceptions.BulkStudentSaveException;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.LecturerService;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.NameUtils;
import vn.iuh.grpc.FacultyFindByIdRequest;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.FacultyServiceGrpc;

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
                        boolean notCommitteeMember = user.getIsCommitteeMember() == null || !user.getIsCommitteeMember();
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
                        boolean notCommitteeMember = user.getIsCommitteeMember() == null || !user.getIsCommitteeMember();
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
                    .filter(user -> user.getIsCommitteeMember() == null || !user.getIsCommitteeMember());
        }
        else {
            users = userRepository.findAllByRolesAndFacultyId(Roles.LECTURER.toString(), facultyId, sort)
                    .filter(user -> user.getIsCommitteeMember() == null || !user.getIsCommitteeMember());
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
}

