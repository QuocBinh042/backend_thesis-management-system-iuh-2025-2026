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
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDegreesInstructorDTO;
import vn.iuh.fit.identity.domain.request.ReqUpdateDetailsInstructorDTO;
import vn.iuh.fit.identity.domain.response.*;
import vn.iuh.fit.identity.exceptions.BulkStudentSaveException;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.InstructorService;
import vn.iuh.fit.identity.services.grpc.client.AcademicGrpcClientService;
import vn.iuh.fit.identity.services.grpc.client.InstructorRegistrationPeriodGrpcClientService;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.NameUtils;
import vn.iuh.grpc.*;

import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstructorServiceImpl implements InstructorService {
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final FacultyContextUtil facultyContextUtil;
    private final AcademicGrpcClientService academicGrpcClientService;
    private final InstructorRegistrationPeriodGrpcClientService instructorRegistrationPeriodGrpcClientService;
    
    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;
    
    @Override
    public Mono<Boolean> saveInstructors(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS) {
        return saveInstructorsInternal(reqSaveInstructorsDTOS, false);
    }

    @Override
    public Mono<Boolean> saveCommitteeMembers(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS) {
        return saveInstructorsInternal(reqSaveInstructorsDTOS, true);
    }

    @Override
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
                                q.addCriteria(Criteria.where("isApproved").ne(false));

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

    @Override
    public Mono<List<String>> findExistingUserIds(List<String> ids) {
        return userRepository.findAllById(ids)
                .filter(user -> user.getRoles().contains(Roles.INSTRUCTOR.toString()))
                .map(User::getId)
                .collectList();
    }

    @Override
    public Flux<ResGetAllInstructorsDTO> getAllInstructorsRegistrationPeriod(@Nullable String facultyId) {
        Flux<User> users;

        if (facultyId != null && !facultyId.isBlank()) {
            users = userRepository.findAllByRolesContainingAndFacultyId(Roles.INSTRUCTOR.toString(), facultyId);
        } else {
            users = userRepository.findAllByRolesContaining(Roles.INSTRUCTOR.toString());
        }

        users = users.filter(user -> user.getIsApproved() == null || user.getIsApproved());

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
                    
                    Boolean isInternal = user.getIsInternal();
                    if ((isInternal == null || !isInternal) && addValue == 0.0) {
                        user.setIsApproved(true);
                    }
                    
                    return userRepository.save(user).thenReturn(true);
                })
                .defaultIfEmpty(false);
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
                                if (u.getIsApproved() != null && !u.getIsApproved()) {
                                    return false;
                                }
                                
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
    public Mono<User> createInstructor(ReqCreateInstructor reqCreateInstructor) {
        return createInstructorInternal(reqCreateInstructor, false);
    }

    @Override
    public Mono<User> createCommitteeMember(ReqCreateInstructor reqCreateInstructor) {
        return createInstructorInternal(reqCreateInstructor, true);
    }

    @Override
    public Mono<User> createExternalInstructor(ReqCreateInstructor reqCreateInstructor) {
        log.info("createExternalInstructor called with email: {}", reqCreateInstructor.getEmail());
        
        // Set giá trị mặc định cho external instructor
        reqCreateInstructor.setIsInternal(false);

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
                    Set<String> roles = new HashSet<>();
                    roles.add(Roles.INSTRUCTOR.toString());
                    user.setRoles(roles);
                    user.setEnabled(true);
                    user.setIsApproved(null);

                    String rawPassword = "Iuh@" + reqCreateInstructor.getUsername() + Year.now().getValue();
                    user.setPassword(passwordEncoder.encode(rawPassword));

                    return userRepository.save(user)
                            .doOnSuccess(savedUser ->
                                    log.info("Created external instructor with ID: {}", savedUser.getId())
                            );
                });
    }

    private Mono<User> createInstructorInternal(ReqCreateInstructor reqCreateInstructor, boolean assignCommitteeRole) {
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
                    Set<String> roles = new HashSet<>();
                    roles.add(Roles.INSTRUCTOR.toString());
                    if (assignCommitteeRole) {
                        roles.add(Roles.COMMITTEE_MEMBER.toString());
                    }
                    user.setRoles(roles);
                    user.setEnabled(true);

                    String rawPassword = "Iuh@" + reqCreateInstructor.getUsername() + Year.now().getValue();
                    user.setPassword(passwordEncoder.encode(rawPassword));

                    return userRepository.save(user)
                            .doOnSuccess(savedUser ->
                                    log.info("Created instructor with ID: {}", savedUser.getId())
                            );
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
                .switchIfEmpty(Mono.error(new UserNotFoundException(
                        "Không tìm thấy người dùng với ID: " + instructorId)))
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

    private Mono<Boolean> saveInstructorsInternal(List<ReqSaveInstructorsDTO> reqSaveInstructorsDTOS, boolean assignCommitteeRole) {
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
                    Set<String> roles = new HashSet<>();
                    roles.add(Roles.INSTRUCTOR.toString());
                    if (assignCommitteeRole) {
                        roles.add(Roles.COMMITTEE_MEMBER.toString());
                    }
                    user.setRoles(roles);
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
}

