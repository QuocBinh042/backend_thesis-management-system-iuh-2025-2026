package vn.iuh.fit.identity.services.impl;

import com.mongodb.lang.Nullable;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqAssignInstructorRoleToLecturerDTO;
import vn.iuh.fit.identity.domain.request.ReqCreateAccountDepartmentDTO;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDegreesInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateUserDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateCommitteeMemberDTO;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.BulkStudentSaveException;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.PaginationService;
import vn.iuh.fit.identity.services.UserService;
import vn.iuh.fit.identity.services.grpc.client.*;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.NameUtils;
import vn.iuh.grpc.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.management.relation.RoleNotFoundException;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserServiceImpl.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    // TEMPORARILY DISABLED - Redis caching disabled
//    private final RedisTemplate<String, Object> redisTemplate;
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    @GrpcClient("thesis-service")
    private ClassGroupServiceGrpc.ClassGroupServiceBlockingStub classGroupServiceStub;
    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;
    private final ProgramGrpcClientService programGrpcClientService;
    private final ProgramVersionGrpcClientService programVersionGrpcClientService;
    private final MajorGrpcClientService majorGrpcClientService;
    private final CohortGrpcClientService cohortGrpcClientService;
    private final AcademicGrpcClientService academicGrpcClientService;
    private final FacultyContextUtil facultyContextUtil;
    private final InstructorRegistrationPeriodGrpcClientService instructorRegistrationPeriodGrpcClientService;
    private final CommitteeGrpcClientService committeeGrpcClientService;

    @Override
    public Mono<User> getUserByUsernameReactive(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)));
    }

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
    public Mono<PaginationResponse<ResStudentDTO>> filterUsers(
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
    public Mono<Boolean> saveInstructors(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS) {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        List<ErrorResponse.ErrorDetail> errorDetails = new ArrayList<>();

        for (ReqSaveInstructorsDTO dto : reqSaveInstructorsDTOS) {
            Set<ConstraintViolation<ReqSaveInstructorsDTO>> violations = validator.validate(dto);
            for (ConstraintViolation<ReqSaveInstructorsDTO> violation : violations) {
                String field = violation.getPropertyPath().toString();
                errorDetails.add(ErrorResponse.ErrorDetail.builder()
                        .field(field)
                        .message(violation.getMessage())
                        .build());
            }
        }

        Map<String, Long> usernameCount = reqSaveInstructorsDTOS.stream()
                .collect(Collectors.groupingBy(ReqSaveInstructorsDTO::getUsername, Collectors.counting()));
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

        return Flux.fromIterable(reqSaveInstructorsDTOS)
                .flatMap(req -> {
                    User user = userMapper.toUserSaveInstructorsDTO(req);
                    user.setRoles(Set.of(Roles.INSTRUCTOR.toString()));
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

    public Flux<ResGetAllInstructorsDTO> getAllInstructors(String sortBy, Sort.Direction direction,
            @Nullable String facultyId) {
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        Flux<User> users;
        if (facultyId != null && !facultyId.isBlank()) {
            users = userRepository.findAllByRolesAndFacultyId(Roles.INSTRUCTOR.toString(), facultyId, sort);
        } else {
            users = userRepository.findAllByRoles(Roles.INSTRUCTOR.toString(), sort);
        }

        return users.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
                .map(facultyName -> {
                    ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                    dto.setFacultyName(facultyName);
                    return dto;
                }))
                .sort((a, b) -> {
                    int result;
                    if ("firstName".equals(sortBy)) {
                        String nameA = NameUtils.extractFirstName(a.getFullName());
                        String nameB = NameUtils.extractFirstName(b.getFullName());
                        result = direction == Sort.Direction.ASC ? 
                            nameA.compareToIgnoreCase(nameB) : 
                            nameB.compareToIgnoreCase(nameA);
                    } else {
                        result = direction == Sort.Direction.ASC ? 
                            a.getFullName().compareToIgnoreCase(b.getFullName()) : 
                            b.getFullName().compareToIgnoreCase(a.getFullName());
                    }
                    // Stable sort: secondary sort by ID when names are equal
                    if (result == 0 && a.getId() != null && b.getId() != null) {
                        result = a.getId().compareTo(b.getId());
                    }
                    return result;
                });
    }

    @Override
    public Mono<PaginationResponse<ResGetAllInstructorsDTO>> filterInstructors(
            Map<String, String> filters,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size) {

        Set<String> allowedKeys = Set.of(
                "facultyId", "majorId",
                "cohortId", "classGroupId", "status", "keyword",
                "isInternal");
        Set<String> allowedSortFields = Set.of("username", "email", "fullName", "createdAt");

        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .cast(JwtAuthenticationToken.class)
                .map(token -> token.getToken().getSubject())
                .flatMap(currentUserId -> userRepository.findById(currentUserId)
                        .flatMap(currentUser -> {
                            String facultyIdToFilter = null;

                            if (currentUser.getFacultyId() != null && !currentUser.getFacultyId().isBlank()) {
                                facultyIdToFilter = currentUser.getFacultyId();
                            } else if (filters.get("facultyId") != null && !filters.get("facultyId").isBlank()) {
                                facultyIdToFilter = filters.get("facultyId");
                            }

                            final String finalFacultyId = facultyIdToFilter;

                            Function<Boolean, Query> buildQuery = (isPaged) -> {
                                Query q = new Query();

                                filters.forEach((key, value) -> {
                                    if (!"keyword".equals(key) && !"facultyId".equals(key)
                                            && allowedKeys.contains(key)
                                            && value != null && !value.isBlank()) {
                                        if ("isInternal".equals(key)) {
                                            q.addCriteria(Criteria.where(key).is(Boolean.parseBoolean(value)));
                                        } else {
                                            q.addCriteria(Criteria.where(key).is(value));
                                        }
                                    }
                                });

                                if (finalFacultyId != null) {
                                    q.addCriteria(Criteria.where("facultyId").is(finalFacultyId));
                                }

                                String keyword = filters.get("keyword");
                                if (keyword != null && !keyword.isBlank()) {
                                    q.addCriteria(new Criteria().orOperator(
                                            Criteria.where("username").regex(keyword, "i"),
                                            Criteria.where("email").regex(keyword, "i"),
                                            Criteria.where("fullName").regex(keyword, "i")));
                                }

                                q.addCriteria(Criteria.where("roles").is(Roles.INSTRUCTOR.toString()));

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

                            Flux<ResGetAllInstructorsDTO> pageFlux = reactiveMongoTemplate.find(pagedQuery, User.class)
                                    .flatMap(user -> facultyContextUtil
                                            .getFacultyName(user.getFacultyId(), "Unknown Faculty")
                                            .map(facultyName -> {
                                                ResGetAllInstructorsDTO dto = userMapper
                                                        .toResGetAllInstructorsDTO(user);
                                                dto.setFacultyName(facultyName);
                                                return dto;
                                            }));

                            return totalMono.zipWith(pageFlux.collectList())
                                    .map(tuple -> new PaginationResponse<>(
                                            tuple.getT1(),
                                            page,
                                            size,
                                            tuple.getT2()));
                        })
                        .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng hiện tại"))));
    }

    public Mono<List<String>> findExistingUserIds(List<String> ids) {
        return userRepository.findAllById(ids)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .map(User::getId)
                .collectList();
    }

    public Flux<ResGetAllInstructorsDTO> getAllInstructorsRegistrationPeriod(@Nullable String facultyId) {
        Flux<User> users;

        if (facultyId != null && !facultyId.isBlank()) {
            users = userRepository.findAllByRolesContainingAndFacultyId(Roles.INSTRUCTOR.toString(), facultyId);
        } else {
            users = userRepository.findAllByRolesContaining(Roles.INSTRUCTOR.toString());
        }

        return users.flatMap(user -> {
            FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                    .setId(user.getFacultyId())
                    .build();

            FacultyFindByIdResponse facultyFindByIdResponse = facultyServiceStub.findById(facultyRequest);
            ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
            dto.setFacultyName(facultyFindByIdResponse.getCode());

            return Mono.just(dto)
                    .switchIfEmpty(Mono.error(new UserNotFoundException(
                            "Không tìm thấy giảng viên với ID: " + user.getUsername())));
        });
    }

    @Override
    public Mono<ResUserFindByIdDTO> findById(String id) {
        return userRepository.findById(id)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy giảng viên với ID: " + id)))
                .map(userMapper::toResUserFindByIdDTO)
                .flatMap(dto -> {
                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                            .setId(dto.getFacultyId())
                            .build();
                    FacultyFindByIdResponse facultyFindByIdResponse = facultyServiceStub.findById(facultyRequest);
                    dto.setFacultyName(facultyFindByIdResponse.getName());
                    dto.setFacultyCode(facultyFindByIdResponse.getCode());
                    return Mono.just(dto);
                });
    }

    // public Mono<ResUserByIdDTO> getUserById(String id) {
    // log.info("Fetching user by ID: {}", id);
    // return userRepository.findById(id)
    // .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người
    // dùng với ID: " + id)))
    // .map(userMapper::toResUserByIdDTO)
    // .flatMap(dto -> {
    // return roleRepository.findAllByNameIn(dto.getRoles())
    // .collectList()
    // .map(roles -> {
    // Set<String> permissionNames = roles.stream()
    // .flatMap(role -> role.getPermissions().stream())
    // .map(String::toUpperCase)
    // .collect(Collectors.toSet());
    //
    // Set<String> roleNames = dto.getRoles().stream()
    // .map(String::toUpperCase)
    // .collect(Collectors.toSet());
    //
    // dto.setPermissions(permissionNames);
    // dto.setRoles(roleNames);
    // return dto;
    // });
    // });
    // }
    @Override
    public Mono<ResUserByIdDTO> getUserById(String id) {
        log.info("Fetching user by ID: {}", id);

        // TEMPORARILY DISABLED - Redis caching disabled
//        String redisKey = "user:" + id;
//        Object cached = redisTemplate.opsForValue().get(redisKey);
//        if (cached instanceof ResUserByIdDTO cachedUser) {
//            log.info("Loaded user from Redis cache");
//            return Mono.just(cachedUser);
//        }

        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + id)))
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

                            // TEMPORARILY DISABLED - Redis caching disabled
//                            redisTemplate.opsForValue().set(redisKey, dto);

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
                            .enabled(true)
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
    public Mono<Boolean> incrementInstructorStudentCount(String instructorId, double addValue, boolean isDoctoral) {
        return userRepository.findById(instructorId)
                .flatMap(user -> {
                    if (isDoctoral) {
                        double current = user.getDoctoralStudentCount() != null ? user.getDoctoralStudentCount() : 0.0;
                        user.setDoctoralStudentCount(current + addValue);
                    } else {
                        double current = user.getMasterStudentCount() != null ? user.getMasterStudentCount() : 0.0;
                        user.setMasterStudentCount(current + addValue);
                    }
                    return userRepository.save(user).thenReturn(true);
                })
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<ResStudentFindByIdDTO> updateStudent(String studentId, ReqCreateUserDto reqUpdateStudentDto) {
        return userRepository.findById(studentId)
                .filter(user -> user.getRoles().contains(Roles.STUDENT.toString()))
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy sinh viên với ID: " + studentId)))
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

                    return userRepository.save(existingStudent);
                })
                .flatMap(user -> Mono.just(userMapper.toResStudentFindByIdDTO(user)));
    }

    @Override
    public Mono<ResStudentFindByIdDTO> getStudentById(String id) {

        return userRepository.findById(id)
                .filter(user -> {
                    return user.getRoles().contains(Roles.STUDENT.toString());
                })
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
                                                        ProgramByIdResponse program = tuple.getT1();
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

    @Override
    public Flux<ResUserByIdDTO> getAllUsers(String sortBy, Direction direction) {
        return roleRepository.findAll()
                .collectList()
                .flatMapMany(allRoles -> userRepository.findAll(Sort.by(direction, sortBy))
                        .map(user -> {
                            ResUserByIdDTO dto = userMapper.toResUserByIdDTO(user);

                            Set<String> permissionNames = allRoles.stream()
                                    .filter(role -> dto.getRoles().contains(role.getName()))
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
    public Flux<ResGetAllInstructorsDTO> getInstructorsNotInRegistrationPeriod(
            String periodId,
            String facultyId,
            String sortBy,
            Sort.Direction direction,
            int page,
            int size,
            String keyword,
            String degrees) {

        return instructorRegistrationPeriodGrpcClientService.getInstructorIdsByPeriodId(periodId)
                .flatMapMany(response -> {
                    Set<String> excludedIds = new HashSet<>(response.getInstructorIdsList());

                    Sort sort = Sort.by(direction != null ? direction : Sort.Direction.ASC,
                            ("firstName".equals(sortBy)) ? "fullName" : sortBy != null ? sortBy : "fullName");

                    if (facultyId == null || facultyId.isBlank()) {
                        return Flux.empty();
                    }

                    Flux<User> baseFlux = userRepository.findAllByRolesAndFacultyId(
                            Roles.INSTRUCTOR.toString(), facultyId, sort);

                    Flux<User> filtered = baseFlux
                            .filter(u -> u.getId() != null && !excludedIds.contains(u.getId()))
                            .filter(u -> {
                                boolean ok = true;
                                if (keyword != null && !keyword.trim().isEmpty()) {
                                    String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
                                    String normalizedFullName = NameUtils.normalizeVietnamese(u.getFullName());
                                    String normalizedUsername = NameUtils.normalizeVietnamese(u.getUsername());
                                    ok = normalizedFullName.contains(normalizedKeyword) || normalizedUsername.contains(normalizedKeyword);
                                }
                                if (ok && degrees != null && !degrees.trim().isEmpty()) {
                                    ok = u.getDegrees() != null && u.getDegrees().stream()
                                            .anyMatch(d -> d.name().toLowerCase().contains(degrees.toLowerCase()));
                                }
                                return ok;
                            });

                    return filtered
                            .map(user -> {
                                ResGetAllInstructorsDTO dto = userMapper.toResGetAllInstructorsDTO(user);
                                return dto;
                            })
                            .sort((a, b) -> {
                                int result;
                                if ("firstName".equals(sortBy)) {
                                    String nameA = NameUtils.extractFirstName(a.getFullName());
                                    String nameB = NameUtils.extractFirstName(b.getFullName());
                                    result = (direction == Sort.Direction.DESC)
                                            ? nameB.compareToIgnoreCase(nameA)
                                            : nameA.compareToIgnoreCase(nameB);
                                } else {
                                    result = (direction == Sort.Direction.DESC)
                                            ? b.getFullName().compareToIgnoreCase(a.getFullName())
                                            : a.getFullName().compareToIgnoreCase(b.getFullName());
                                }
                                if (result == 0 && a.getId() != null && b.getId() != null) {
                                    result = a.getId().compareTo(b.getId());
                                }
                                return result;
                            });
                });
    }

    @Override
    public Mono<ResUserByIdDTO> updateUser(String userId, ReqUpdateUserDTO reqUpdateUserDTO) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Không tìm thấy người dùng với ID: " + userId)))
                .flatMap(existingUser -> {
                    if (reqUpdateUserDTO.getRoleName() != null && !reqUpdateUserDTO.getRoleName().isEmpty()) {
                        Set<String> existingRoles = existingUser.getRoles();
                        List<String> newRoles = reqUpdateUserDTO.getRoleName();

                        List<String> duplicated = newRoles.stream()
                                .filter(existingRoles::contains)
                                .toList();

                        if (!duplicated.isEmpty()) {
                            return Mono.error(new IllegalArgumentException(
                                    "Các role đã tồn tại: " + String.join(", ", duplicated)));
                        }

                        existingRoles.addAll(newRoles);
                        existingUser.setRoles(existingRoles);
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
    public Mono<User> createInstructor(ReqCreateInstructor reqCreateInstructor) {

        log.info("createInstructor called with username: {}, email: {}",
                reqCreateInstructor.getUsername(), reqCreateInstructor.getEmail());
        Mono<Boolean> usernameExists = userRepository.findByUsername(reqCreateInstructor.getUsername()).hasElement();
        Mono<Boolean> emailExists = userRepository.findByEmail(reqCreateInstructor.getEmail()).hasElement();

        return Mono.zip(usernameExists, emailExists)
                .flatMap(tuple -> {
                    boolean usernameTaken = tuple.getT1();
                    boolean emailTaken = tuple.getT2();

                    if (usernameTaken) {
                        return Mono.error(new UserNotFoundException(
                                "Người dùng đã tồn tại với username: " + reqCreateInstructor.getUsername()));
                    }

                    if (emailTaken) {
                        return Mono.error(new UserNotFoundException(
                                "Người dùng đã tồn tại với email: " + reqCreateInstructor.getEmail()));
                    }

                    User user = userMapper.toUserCreateInstructor(reqCreateInstructor);
                    user.setRoles(Set.of(Roles.INSTRUCTOR.toString()));
                    user.setEnabled(true);

                    String rawPassword = "Iuh@" + reqCreateInstructor.getUsername() + Year.now().getValue();
                    user.setPassword(passwordEncoder.encode(rawPassword));

                    return userRepository.save(user)
                            .flatMap(savedUser -> {
                                AcademicHistoryCreateRequest grpcRequest = AcademicHistoryCreateRequest.newBuilder()
                                        .setUserId(savedUser.getId())
                                        .setOrganization(reqCreateInstructor.getOrganization())
                                        .setPosition(reqCreateInstructor.getPosition())
                                        .setEffectiveDate(Instant.now().toString())
                                        .addAllDegrees(reqCreateInstructor.getDegrees().stream()
                                                .map(Enum::name)
                                                .toList())
                                        .build();

                                return academicGrpcClientService.createAcademicHistory(grpcRequest)
                                        .doOnNext(response -> log.info("Created academic history with ID: {}",
                                                response.getId()))
                                        .thenReturn(savedUser);
                            });
                });
    }

    @Override
    public Mono<ResInstructorByIdDTO> getInstructorById(String instructorId) {
        return userRepository.findById(instructorId)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .switchIfEmpty(
                        Mono.error(new UserNotFoundException("Không tìm thấy giảng viên với ID: " + instructorId)))
                .flatMap(user -> {
                    ResInstructorByIdDTO dto = userMapper.toResInstructorByIdDTO(user);

                    if (user.getFacultyId() == null || user.getFacultyId().isBlank()) {
                        return Mono.just(dto);
                    }

                    FacultyFindByIdRequest facultyRequest = FacultyFindByIdRequest.newBuilder()
                            .setId(user.getFacultyId())
                            .build();
                    FacultyFindByIdResponse facultyResponse = facultyServiceStub.findById(facultyRequest);
                    dto.setFacultyName(facultyResponse.getName());
                    dto.setFacultyCode(facultyResponse.getCode());
                    return Mono.just(dto);
                });
    }

    @Override
    public Mono<ResInstructorByIdDTO> updateInstructor(String instructorId,
            ReqUpdateDetailsInstructorDTO reqUpdateDetailsInstructorDTO) {

        return userRepository.findById(instructorId)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .switchIfEmpty(Mono.error(new UserNotFoundException(
                        "Không tìm thấy giảng viên với ID: " + instructorId)))
                .flatMap(existingUser -> {
                    Mono<User> emailCheckMono;

                    if (existingUser.getEmail() != null
                            && !existingUser.getEmail().equals(reqUpdateDetailsInstructorDTO.getEmail())) {
                        emailCheckMono = userRepository.findByEmail(reqUpdateDetailsInstructorDTO.getEmail())
                                .hasElement()
                                .flatMap(emailExists -> {
                                    if (emailExists.booleanValue()) {
                                        return Mono.error(new NotFoundException(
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
                        user.setEnabled(reqUpdateDetailsInstructorDTO.getEnabled());
                        user.setIsInternal(reqUpdateDetailsInstructorDTO.getIsInternal());
                        user.setFacultyId(reqUpdateDetailsInstructorDTO.getFacultyId());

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
                                log.info("Degrees will change for instructor {}: {} -> {}", 
                                    instructorId, currentDegrees, reqUpdateDetailsInstructorDTO.getAcademicDegrees());
                            }
                        } else {
                            willDegreesChange = false;
                        }

                        if (reqUpdateDetailsInstructorDTO.getOrganization() != null) {
                            String currentOrg = currentOrganization != null ? currentOrganization : "";
                            String newOrg = reqUpdateDetailsInstructorDTO.getOrganization();
                            willOrganizationChange = !currentOrg.equals(newOrg);
                            if (willOrganizationChange) {
                                log.info("Organization will change for instructor {}: '{}' -> '{}'", 
                                    instructorId, currentOrg, newOrg);
                            }
                        } else {
                            willOrganizationChange = false;
                        }

                        if (reqUpdateDetailsInstructorDTO.getPosition() != null) {
                            String currentPos = currentPosition != null ? currentPosition : "";
                            String newPos = reqUpdateDetailsInstructorDTO.getPosition();
                            willPositionChange = !currentPos.equals(newPos);
                            if (willPositionChange) {
                                log.info("Position will change for instructor {}: '{}' -> '{}'", 
                                    instructorId, currentPos, newPos);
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
                                        log.info("Creating academic history record for instructor {} with PREVIOUS values. Changes: degrees={}, organization={}, position={}", 
                                            instructorId, willDegreesChange, willOrganizationChange, willPositionChange);
                                        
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
                                        log.info("No academic changes detected for instructor {}", instructorId);
                                        return Mono.just(updatedUser);
                                    }
                                });
                    });
                })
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
    public Mono<ResInstructorByIdDTO> updateDegreesInstructor(String instructorId,
            ReqUpdateDegreesInstructorDTO reqUpdateDegreesInstructorDTO) {
        return userRepository.findById(instructorId)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .flatMap(user -> {
                    boolean degreesChanged = !user.getDegrees()
                            .equals(reqUpdateDegreesInstructorDTO.getAcademicDegrees());
                    if (!degreesChanged) {
                        return Mono.error(new IllegalArgumentException("No changes in academic degrees"));
                    }
                    user.setDegrees(reqUpdateDegreesInstructorDTO.getAcademicDegrees());
                    return userRepository.save(user)
                            .map(userMapper::toResInstructorByIdDTO)
                            .flatMap(resInstructorByIdDTO -> {
                                AcademicHistoryCreateRequest grpcRequest = AcademicHistoryCreateRequest
                                        .newBuilder()
                                        .setUserId(user.getId())
                                        .setOrganization(user.getOrganization())
                                        .setPosition(user.getPosition())
                                        .setEffectiveDate(Instant.now().toString())
                                        .addAllDegrees(user.getDegrees().stream().map(Enum::name).toList())
                                        .build();

                                return academicGrpcClientService.createAcademicHistory(grpcRequest)
                                        .doOnNext(response -> log.info(
                                                "Updated academic history with ID: {}", response.getId()))
                                        .thenReturn(resInstructorByIdDTO);
                            });
                });
    }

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
    public Flux<ResGetAllInstructorsDTO> getCommitteeMembers(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        Flux<User> users;
        Sort sort = Sort.by(Sort.Direction.ASC, "fullName");

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()))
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
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()))
                    .filter(user -> {
                        String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                        String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                        return normalizedFullName.contains(normalizedKeyword) || 
                               normalizedUsername.contains(normalizedKeyword);
                    });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            users = userRepository.findAllByRolesAndFacultyIdAndIsCommitteeMemberAndDegreesContaining(
                    Roles.LECTURER.toString(), facultyId, true, degrees, sort);
        }
        else {
            users = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, sort)
                    .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));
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
    public Flux<ResGetAllInstructorsDTO> getAvailableCommitteeMembersByFaculty(String facultyId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS-BY-FACULTY] facultyId={}, keyword={}, degrees={}", 
                facultyId, keyword, degrees);

        Flux<User> allLecturers = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, false, Sort.by(Sort.Direction.ASC, "fullName"))
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));

        if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
            String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
            allLecturers = allLecturers.filter(user -> {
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
            allLecturers = allLecturers.filter(user -> {
                String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                return normalizedFullName.contains(normalizedKeyword) || 
                       normalizedUsername.contains(normalizedKeyword);
            });
        }
        else if (degrees != null && !degrees.trim().isEmpty()) {
            allLecturers = allLecturers.filter(user -> 
                user.getDegrees() != null && 
                user.getDegrees().stream()
                        .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase())));
        }

        return allLecturers.flatMapSequential(user -> facultyContextUtil.getFacultyName(user.getFacultyId(), "Unknown Faculty")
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
    public Flux<ResCommitteeMemberDTO> getAvailableCommitteeMembers(String facultyId, String committeeId, String sortBy, Sort.Direction direction, String keyword, String degrees) {
        log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS] facultyId={}, committeeId={}, keyword={}, degrees={}", 
                facultyId, committeeId, keyword, degrees);

        Flux<User> allCommitteeMembers = userRepository.findAllByFacultyIdAndIsCommitteeMember(facultyId, true, Sort.by(Sort.Direction.ASC, "fullName"))
                .filter(user -> user.getRoles().contains(Roles.LECTURER.toString()));

        return committeeGrpcClientService.getCommitteeMembers(committeeId)
                .map(response -> new HashSet<>(response.getMemberIdsList()))
                .onErrorReturn(new HashSet<>())
                .flatMapMany(currentUserIds -> {
                    return committeeGrpcClientService.getCommitteeInfo(committeeId)
                            .map(committeeInfo -> committeeInfo.getPeriodId())
                            .onErrorReturn("unknown")
                            .flatMapMany(currentPeriodId -> {
                                return committeeGrpcClientService.getAllCommitteesWithMembersByPeriod(currentPeriodId)
                                        .map(response -> {
                                            Map<String, String> userToCommitteeMap = new HashMap<>();
                                            for (CommitteeWithMembers committee : response.getCommitteesList()) {
                                                if (!committee.getId().equals(committeeId)) {
                                                    for (String userId : committee.getMemberIdsList()) {
                                                        userToCommitteeMap.put(userId, committee.getName());
                                                    }
                                                }
                                            }
                                            return userToCommitteeMap;
                                        })
                                        .onErrorReturn(new HashMap<>())
                                        .flatMapMany(userToCommitteeMap -> {
                    log.info("[GET-AVAILABLE-COMMITTEE-MEMBERS] Current members in committee {}: {}", committeeId, currentUserIds);

                    Flux<User> availableMembers = allCommitteeMembers
                            .filter(user -> !currentUserIds.contains(user.getId()));

                    if (keyword != null && !keyword.trim().isEmpty() && degrees != null && !degrees.trim().isEmpty()) {
                        String normalizedKeyword = NameUtils.normalizeVietnamese(keyword);
                        availableMembers = availableMembers.filter(user -> {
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
                        availableMembers = availableMembers.filter(user -> {
                            String normalizedFullName = NameUtils.normalizeVietnamese(user.getFullName());
                            String normalizedUsername = NameUtils.normalizeVietnamese(user.getUsername());
                            return normalizedFullName.contains(normalizedKeyword) || 
                                   normalizedUsername.contains(normalizedKeyword);
                        });
                    }
                    else if (degrees != null && !degrees.trim().isEmpty()) {
                        availableMembers = availableMembers.filter(user -> 
                            user.getDegrees() != null && 
                            user.getDegrees().stream()
                                    .anyMatch(degree -> degree.name().toLowerCase().contains(degrees.toLowerCase())));
                    }

                    return availableMembers.map(user -> {
                        String committeeName = userToCommitteeMap.get(user.getId());
                        boolean inOtherCommittee = committeeName != null;
                        
                        ResCommitteeMemberDTO dto = ResCommitteeMemberDTO.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .fullName(user.getFullName())
                                .email(user.getEmail())
                                .isInternal(user.getIsInternal())
                                .organization(user.getOrganization())
                                .degrees(user.getDegrees())
                                .phoneNumber(user.getPhoneNumber())
                                .inOtherCommittee(inOtherCommittee)
                                .committeeName(committeeName)
                                .build();
                        
                        return dto;
                    })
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
                                        });
                            });
                })
                .doOnError(error -> log.error("[GET-AVAILABLE-COMMITTEE-MEMBERS] Error: {}", error.getMessage()));
    }

    @Override
    public Mono<Boolean> updateCommitteeMemberStatus(ReqUpdateCommitteeMemberDTO request) {
        log.info("Updating committee member status for user IDs: {}", request.getUserIds());
        
        return Flux.fromIterable(request.getUserIds())
                .flatMap(userId -> userRepository.findById(userId)
                        .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with ID: " + userId)))
                        .flatMap(user -> {
                            Boolean currentStatus = user.getIsCommitteeMember();
                            boolean isCurrentlyCommitteeMember = currentStatus != null && currentStatus;
                            user.setIsCommitteeMember(!isCurrentlyCommitteeMember);
                            
                            log.info("Updating user {} committee member status from {} to {}", 
                                    userId, currentStatus, !isCurrentlyCommitteeMember);
                            
                            return userRepository.save(user);
                        }))
                .then(Mono.just(true))
                .doOnSuccess(success -> 
                        log.info("Successfully updated committee member status for {} users", request.getUserIds().size()))
                .doOnError(error -> 
                        log.error("Error updating committee member status: {}", error.getMessage()))
                .onErrorReturn(false);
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
                .doOnError(error -> log.error("Error checking users by facultyId {}: {}", facultyId, error.getMessage()));
    }

    @Override
    public Mono<List<String>> getStudentIdsByCohortAndMajor(String cohortId, String majorId) {
        log.info("Getting student IDs by cohortId={}, majorId={}", cohortId, majorId);
        
        return userRepository.findByCohortIdAndMajorId(cohortId, majorId)
                .map(User::getId)
                .collectList()
                .doOnNext(ids -> log.info("Found {} students for cohortId={}, majorId={}", ids.size(), cohortId, majorId))
                .doOnError(error -> log.error("Error getting students by cohortId={}, majorId={}: {}", 
                        cohortId, majorId, error.getMessage()));
    }

}
