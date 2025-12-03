package vn.iuh.fit.identity.services.impl;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.BulkStudentSaveException;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.StudentService;
import vn.iuh.fit.identity.services.grpc.client.CohortGrpcClientService;
import vn.iuh.fit.identity.services.grpc.client.MajorGrpcClientService;
import vn.iuh.fit.identity.services.grpc.client.ProgramGrpcClientService;
import vn.iuh.fit.identity.services.grpc.client.ProgramVersionGrpcClientService;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.grpc.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final FacultyContextUtil facultyContextUtil;
    private final MajorGrpcClientService majorGrpcClientService;
    private final CohortGrpcClientService cohortGrpcClientService;
    private final ProgramGrpcClientService programGrpcClientService;
    private final ProgramVersionGrpcClientService programVersionGrpcClientService;
    
    @GrpcClient("thesis-service")
    private ClassGroupServiceGrpc.ClassGroupServiceBlockingStub classGroupServiceStub;
    
    @Override
    public Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto) {
        User user = userMapper.toUser(reqCreateUserDto);
        String username = user.getUsername();
        return userRepository.findByUsername(username)
                .flatMap(existingUser -> Mono.<ResCreateUserDto>error(
                        new UserNotFoundException("Username already exists: " + username)))
                .switchIfEmpty(Mono.defer(() -> {
                    try {
                        String rawPassword = user.getDateOfBirth()
                                .format(DateTimeFormatter.ofPattern("ddMMyyyy"));

                        user.setPassword(passwordEncoder.encode(rawPassword));
                        user.setRoles(Set.of(reqCreateUserDto.getRole()));

                        return userRepository.save(user)
                                .map(userMapper::toResCreateUserDto);
                    } catch (Exception e) {
                        log.error("Error saving student: {}", e.getMessage());
                        return Mono.<ResCreateUserDto>error(
                                new RuntimeException("Error saving student: " + e.getMessage()));
                    }
                }));
    }

    @Override
    public Mono<Boolean> saveStudents(List<ReqSaveStudentsDTO> reqList) {
        List<ErrorResponse.ErrorDetail> errorDetails = new ArrayList<>();

        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        for (ReqSaveStudentsDTO dto : reqList) {
            Set<ConstraintViolation<ReqSaveStudentsDTO>> violations = validator.validate(dto);
            for (ConstraintViolation<ReqSaveStudentsDTO> violation : violations) {
                String field = violation.getPropertyPath().toString();
                errorDetails.add(ErrorResponse.ErrorDetail.builder()
                        .field(field)
                        .message(violation.getMessage())
                        .build());
            }
        }

        Map<String, Long> usernameCount = reqList.stream()
                .collect(Collectors.groupingBy(ReqSaveStudentsDTO::getUsername, Collectors.counting()));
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

        return Flux.fromIterable(reqList)
                .flatMap(req -> {
                    Boolean gender = "Nam".equalsIgnoreCase(req.getGender());
                    User user = User.builder()
                            .username(req.getUsername())
                            .fullName(req.getFullName())
                            .email(req.getEmail())
                            .dateOfBirth(req.getDateOfBirth())
                            .cohortId(req.getCohortId())
                            .facultyId(req.getFacultyId())
                            .majorId(req.getMajorId())
                            .gender(gender)
                            .classGroupId(req.getClassGroupId())
                            .masterTrack(req.getMasterTrack())
                            .roles(Set.of(req.getRole()))
                            .build();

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
                                    String rawPassword = user.getDateOfBirth()
                                            .format(DateTimeFormatter.ofPattern("ddMMyyyy"));
                                    user.setPassword(passwordEncoder.encode(rawPassword));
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
                        throw new BulkStudentSaveException("Import một số học viên thất bại", errorDetails);
                    }
                    return Mono.just(true);
                }));
    }

    @Override
    public Flux<ResStudentDTO> getAllStudents(String sortBy, Sort.Direction direction) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .cast(JwtAuthenticationToken.class)
                .map(token -> token.getToken().getSubject())
                .flatMap(currentUserId -> userRepository.findById(currentUserId))
                .flatMapMany(currentUser -> {
                    String facultyId = currentUser.getFacultyId();

                    Flux<User> users;
                    if (facultyId != null && !facultyId.isBlank()) {
                        users = userRepository.findAllByRolesAndFacultyId(Roles.STUDENT.toString(), facultyId,
                                Sort.by(direction, sortBy));
                    } else {
                        users = userRepository.findAllByRoles(Roles.STUDENT.toString(), Sort.by(direction, sortBy));
                    }

                    return users.flatMap(user -> {
                        ClassGroupFIndByIdRequest classGroupRequest = ClassGroupFIndByIdRequest.newBuilder()
                                .setId(user.getClassGroupId())
                                .build();

                        Mono<ClassGroupFindByIdResponse> classGroupMono = Mono
                                .fromCallable(() -> classGroupServiceStub.findById(classGroupRequest));

                        Mono<MajorByIdResponse> majorMono = majorGrpcClientService.findMajorById(user.getMajorId());

                        Mono<String> facultyNameMono = facultyContextUtil.getFacultyName(user.getFacultyId(),
                                "Unknown Faculty");

                        return Mono.zip(classGroupMono, majorMono, facultyNameMono)
                                .map(tuple -> {
                                    ClassGroupFindByIdResponse classGroup = tuple.getT1();
                                    MajorByIdResponse major = tuple.getT2();

                                    user.setClassName(classGroup.getCode());
                                    user.setMajorName(major.getName());
                                    return user;
                                });
                    })
                            .map(userMapper::toResStudentDTO);
                });
    }

    @Override
    public Mono<PaginationResponse<ResStudentDTO>> filterStudents(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size) {
        Set<String> allowedKeys = Set.of(
                "facultyId", "majorId", "masterTrack",
                "cohortId", "classGroupId", "status", "keyword", "role");
        Set<String> allowedSortFields = Set.of("username", "email", "fullName", "createdAt", "masterTrack");

        String role = filters.getOrDefault("role", Roles.STUDENT_MASTER.toString());

        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .cast(JwtAuthenticationToken.class)
                .map(token -> token.getToken().getSubject())
                .flatMap(currentUserId -> userRepository.findById(currentUserId))
                .flatMap(currentUser -> {
                    String facultyIdToFilter = currentUser.getFacultyId();

                    Function<Boolean, Query> buildQuery = (isPaged) -> {
                        Query q = new Query();

                        filters.forEach((key, value) -> {
                            if (!"keyword".equals(key) && !"role".equals(key) && !"facultyId".equals(key)
                                    && allowedKeys.contains(key)
                                    && value != null && !value.isBlank()) {
                                q.addCriteria(Criteria.where(key).is(value));
                            }
                        });

                        if (facultyIdToFilter != null && !facultyIdToFilter.isBlank()) {
                            q.addCriteria(Criteria.where("facultyId").is(facultyIdToFilter));
                        }

                        String keyword = filters.get("keyword");
                        if (keyword != null && !keyword.isBlank()) {
                            q.addCriteria(new Criteria().orOperator(
                                    Criteria.where("username").regex(keyword, "i"),
                                    Criteria.where("email").regex(keyword, "i"),
                                    Criteria.where("fullName").regex(keyword, "i")));
                        }

                        q.addCriteria(Criteria.where("roles").is(role));

                        if (sortBy != null && direction != null && allowedSortFields.contains(sortBy)) {
                            q.with(Sort.by(direction, sortBy));
                        }

                        if (isPaged) {
                            q.skip((long) (page - 1) * size).limit(size);
                        }
                        return q;
                    };

                    Query countQuery = buildQuery.apply(false);
                    Query pagedQuery = buildQuery.apply(true);

                    Mono<Long> totalMono = reactiveMongoTemplate.count(countQuery, User.class);

                    Flux<ResStudentDTO> contentFlux = reactiveMongoTemplate.find(pagedQuery, User.class)
                            .flatMap(user -> {
                                ClassGroupFIndByIdRequest grpReq = ClassGroupFIndByIdRequest.newBuilder()
                                        .setId(user.getClassGroupId())
                                        .build();
                                Mono<ClassGroupFindByIdResponse> grpMono = Mono
                                        .fromCallable(() -> classGroupServiceStub.findById(grpReq));
                                Mono<MajorByIdResponse> majorMono = majorGrpcClientService
                                        .findMajorById(user.getMajorId());

                                Mono<String> facultyNameMono = facultyContextUtil.getFacultyName(user.getFacultyId(),
                                        "Unknown Faculty");

                                return Mono.zip(grpMono, majorMono, facultyNameMono)
                                        .map(tuple -> {
                                            user.setClassName(tuple.getT1().getCode());
                                            user.setMajorName(tuple.getT2().getName());
                                            return user;
                                        });
                            })
                            .map(u -> {
                                ResStudentDTO dto = userMapper.toResStudentDTO(u);
                                dto.setRole(role);
                                return dto;
                            });

                    return totalMono
                            .zipWith(contentFlux.collectList())
                            .map(tuple -> new PaginationResponse<>(
                                    tuple.getT1(),
                                    page,
                                    size,
                                    tuple.getT2()));
                })
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng hiện tại")));
    }

    @Override
    public Mono<ResStudentFindByIdDTO> updateStudent(String studentId, ReqCreateUserDto reqUpdateStudentDto) {
        return userRepository.findById(studentId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + studentId)))
                .flatMap(existingStudent -> {
                    existingStudent.setUsername(reqUpdateStudentDto.getUsername());
                    existingStudent.setFullName(reqUpdateStudentDto.getFullName());
                    existingStudent.setEmail(reqUpdateStudentDto.getEmail());
                    existingStudent.setDateOfBirth(reqUpdateStudentDto.getDateOfBirth());
                    existingStudent.setGender(reqUpdateStudentDto.getGender());
                    existingStudent.setClassGroupId(reqUpdateStudentDto.getClassGroupId());
                    existingStudent.setCohortId(reqUpdateStudentDto.getCohortId());
                    existingStudent.setFacultyId(reqUpdateStudentDto.getFacultyId());
                    existingStudent.setMajorId(reqUpdateStudentDto.getMajorId());
                    existingStudent.setMasterTrack(reqUpdateStudentDto.getMasterTrack());
                    if (reqUpdateStudentDto.getEnabled() != null) {
                        existingStudent.setEnabled(reqUpdateStudentDto.getEnabled());
                    }
                    return userRepository.save(existingStudent);
                })
                .flatMap(user -> Mono.just(userMapper.toResStudentFindByIdDTO(user)));
    }

    @Override
    public Mono<ResStudentFindByIdDTO> getStudentById(String id) {
        return userRepository.findById(id)
                .filter(user -> user.getRoles().contains(Roles.STUDENT.toString()))
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy sinh viên với ID: " + id)))
                .flatMap(user -> {
                    ResStudentFindByIdDTO dto = userMapper.toResStudentFindByIdDTO(user);

                    if (user.getMajorId() == null) {
                        return Mono.just(dto);
                    }

                    return cohortGrpcClientService.findCohortById(user.getCohortId())
                            .switchIfEmpty(Mono.error(
                                    new UserNotFoundException("Không tìm thấy khóa học với ID: " + user.getCohortId())))
                            .flatMap(cohortResponse -> {
                                CohortFindByIdResponse cohort = CohortFindByIdResponse.newBuilder()
                                        .setId(cohortResponse.getId())
                                        .setName(cohortResponse.getName())
                                        .setIntakeYear(cohortResponse.getIntakeYear())
                                        .setGraduationYear(cohortResponse.getGraduationYear())
                                        .setBatch(cohortResponse.getBatch())
                                        .setStatus(cohortResponse.getStatus())
                                        .addAllProgramVersionInfo(cohortResponse.getProgramVersionInfoList())
                                        .build();

                                if (cohort.getProgramVersionInfoList().isEmpty()) {
                                    return Mono.error(new UserNotFoundException(
                                            "Không tìm thấy thông tin phiên bản chương trình cho cohort: " + cohort.getId()));
                                }
                                
                                String programVersionId = cohort.getProgramVersionInfoList().get(0).getProgramVersionId();
                                return programVersionGrpcClientService
                                        .findProgramVersionById(programVersionId)
                                        .switchIfEmpty(Mono.error(new UserNotFoundException(
                                                "Không tìm thấy phiên bản chương trình với ID: " + programVersionId)))
                                        .flatMap(programVersionResponse -> {
                                            Mono<ProgramByIdResponse> programMono = programGrpcClientService
                                                    .findProgramById(programVersionResponse.getProgramId())
                                                    .switchIfEmpty(Mono.error(new UserNotFoundException(
                                                            "Không tìm thấy chương trình với ID: "
                                                                    + programVersionResponse.getProgramId())));

                                            Mono<MajorByIdResponse> majorMono = majorGrpcClientService
                                                    .findMajorById(user.getMajorId())
                                                    .switchIfEmpty(Mono.error(new UserNotFoundException(
                                                            "Không tìm thấy chuyên ngành với ID: "
                                                                    + user.getMajorId())));
                                            return Mono.zip(programMono, majorMono)
                                                    .map(tuple -> {
                                                        MajorByIdResponse major = tuple.getT2();

                                                        dto.setMajorName(major.getName());
                                                        dto.setMajorCode(major.getCode());
                                                        dto.setCohortName(cohort.getName());

                                                        return dto;
                                                    });
                                        });
                            });
                });
    }
}

