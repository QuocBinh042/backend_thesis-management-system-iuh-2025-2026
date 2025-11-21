package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.Role;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResAccountDTO;
import vn.iuh.fit.identity.domain.response.ResChangePasswordDTO;
import vn.iuh.fit.identity.domain.response.ResRolesToPermissionsDTO;
import vn.iuh.fit.identity.domain.response.ResSignInDTO;
import vn.iuh.fit.identity.domain.response.ResRoleDTO;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.services.grpc.client.CohortGrpcClientService;
import vn.iuh.fit.identity.services.grpc.client.MajorGrpcClientService;
import vn.iuh.fit.identity.services.kafka.ReactiveKafkaProducerService;
import vn.iuh.kafka.dto.WelcomeEmailMessage;
import vn.iuh.kafka.topics.KafkaTopics;
import vn.iuh.fit.identity.utils.FacultyContextUtil;
import vn.iuh.fit.identity.utils.SecurityUtil;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.web.server.ResponseStatusException;
import vn.iuh.grpc.ClassGroupFIndByIdRequest;
import vn.iuh.grpc.ClassGroupFindByIdResponse;
import vn.iuh.grpc.ClassGroupServiceGrpc;
import vn.iuh.grpc.CohortFindByIdResponse;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.MajorByIdResponse;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthServiceImpl.java
 * @date 6/4/2025 1:33 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final SecurityUtil securityUtil;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final ReactiveAuthenticationManager reactiveAuthenticationManager;
    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
    private final PasswordEncoder passwordEncoder;
    private final ReactiveKafkaProducerService kafkaProducer;
    private final FacultyContextUtil facultyContextUtil;
    private final CohortGrpcClientService cohortGrpcClientService;
    private final MajorGrpcClientService majorGrpcClientService;
    @Value("${spring.security.authentication.jwt.refresh-token-validity-in-seconds}")
    private Long refreshTokenValidityInSeconds;

    private final PermissionRepository permissionRepository;
    
    @GrpcClient("thesis-service")
    private ClassGroupServiceGrpc.ClassGroupServiceBlockingStub classGroupServiceStub;

    @Override
    public Mono<ResSignInDTO> signIn(ReqSignInDTO reqSignInDTO) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                reqSignInDTO.getUsername(), reqSignInDTO.getPassword());

        return reactiveAuthenticationManager.authenticate(authenticationToken)
                .flatMap(authentication -> userRepository.findByUsername(authentication.getName()))
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                .flatMap(user -> {
                    boolean isFirstLogin = !user.isEnabled();
                    if (isFirstLogin) {
                        user.setEnabled(true);
                        return userRepository.save(user)
                                .flatMap(savedUser -> sendWelcomeEmail(savedUser)
                                        .onErrorResume(e -> {
                                            log.error("Failed to send welcome email to: {}", savedUser.getEmail(), e);
                                            return Mono.empty();
                                        })
                                        .thenReturn(savedUser));
                    }
                    return Mono.just(user);
                })
                .flatMap(user -> roleRepository.findAllByNameIn(user.getRoles())
                        .collectList()
                        .flatMap(roles -> {
                            if (roles.isEmpty()) {
                                return Mono.error(new RuntimeException("Role not found"));
                            }

                            List<String> permissions = roles.stream()
                                    .flatMap(role -> role.getPermissions().stream())
                                    .distinct()
                                    .toList();

                            Set<String> roleNames = roles.stream()
                                    .map(Role::getName)
                                    .collect(Collectors.toSet());

                            String accessToken = securityUtil.createAccessToken(user, roleNames, permissions);
                            String refreshToken = securityUtil.createRefreshToken(user, roleNames, permissions);

                            return Mono.just(userMapper.toResSignInDTO(user, roleNames, accessToken, refreshToken));
                        }));
    }

    private Mono<Void> sendWelcomeEmail(User user) {
        Mono<String> facultyNameMono = facultyContextUtil.getFacultyName(user.getFacultyId(), "");
        Mono<String> facultyCodeMono = facultyContextUtil.findFacultyById(user.getFacultyId())
                .map(FacultyFindByIdResponse::getCode)
                .defaultIfEmpty("");

        Mono<String> cohortNameMono = user.getCohortId() != null && !user.getCohortId().isEmpty()
                ? cohortGrpcClientService.findCohortById(user.getCohortId())
                        .map(CohortFindByIdResponse::getName)
                        .onErrorResume(e -> {
                            log.warn("Failed to fetch cohort for user {}: {}", user.getId(), e.getMessage());
                            return Mono.just(user.getCohortName() != null ? user.getCohortName() : "");
                        })
                : Mono.just(user.getCohortName() != null ? user.getCohortName() : "");

        Mono<String> majorNameMono = user.getMajorId() != null && !user.getMajorId().isEmpty()
                ? majorGrpcClientService.findMajorById(user.getMajorId())
                        .map(MajorByIdResponse::getName)
                        .onErrorResume(e -> {
                            log.warn("Failed to fetch major for user {}: {}", user.getId(), e.getMessage());
                            return Mono.just(user.getMajorName() != null ? user.getMajorName() : "");
                        })
                : Mono.just(user.getMajorName() != null ? user.getMajorName() : "");

        Mono<String> majorCodeMono = user.getMajorId() != null && !user.getMajorId().isEmpty()
                ? majorGrpcClientService.findMajorById(user.getMajorId())
                        .map(MajorByIdResponse::getCode)
                        .onErrorResume(e -> Mono.just(""))
                : Mono.just("");

        Mono<String> classNameMono = user.getClassGroupId() != null && !user.getClassGroupId().isEmpty()
                ? Mono.fromCallable(() -> {
                    ClassGroupFIndByIdRequest request = ClassGroupFIndByIdRequest.newBuilder()
                            .setId(user.getClassGroupId())
                            .build();
                    ClassGroupFindByIdResponse response = classGroupServiceStub.findById(request);
                    return response.getName();
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> {
                    log.warn("Failed to fetch class group for user {}: {}", user.getId(), e.getMessage());
                    return Mono.just(user.getClassName() != null ? user.getClassName() : "");
                })
                : Mono.just(user.getClassName() != null ? user.getClassName() : "");

        Mono<String> classCodeMono = user.getClassGroupId() != null && !user.getClassGroupId().isEmpty()
                ? Mono.fromCallable(() -> {
                    ClassGroupFIndByIdRequest request = ClassGroupFIndByIdRequest.newBuilder()
                            .setId(user.getClassGroupId())
                            .build();
                    ClassGroupFindByIdResponse response = classGroupServiceStub.findById(request);
                    return response.getCode();
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> Mono.just(""))
                : Mono.just("");

        return Mono.zip(facultyNameMono, facultyCodeMono, cohortNameMono, majorNameMono, majorCodeMono, classNameMono)
                .flatMap(tuple -> {
                    String facultyName = tuple.getT1();
                    String facultyCode = tuple.getT2();
                    String cohortName = tuple.getT3();
                    String majorName = tuple.getT4();
                    String majorCode = tuple.getT5();
                    String className = tuple.getT6();

                    return classCodeMono.flatMap(classCode -> {
                            WelcomeEmailMessage message = WelcomeEmailMessage.builder()
                                    .email(user.getEmail())
                                    .recipientName(user.getFullName())
                                    .username(user.getUsername())
                                    .facultyName(facultyName)
                                    .facultyCode(facultyCode)
                                    .cohortName(cohortName)
                                    .majorName(majorName)
                                    .majorCode(majorCode)
                                    .className(className)
                                    .classCode(classCode)
                                    .timestamp(java.time.Instant.now())
                                    .build();
                            
                            return kafkaProducer.send(KafkaTopics.EMAIL_WELCOME, user.getEmail(), message)
                                    .doOnSuccess(result -> 
                                            log.info("Welcome email notification sent to Kafka successfully - to: {}", user.getEmail())
                                    )
                                    .doOnError(error -> 
                                            log.error("Error sending welcome email notification to Kafka - to: {}", user.getEmail(), error)
                                    );
                    });
                })
                .onErrorResume(e -> {
                    log.error("Error sending welcome email to user {}: {}", user.getEmail(), e.getMessage());
                    return Mono.empty();
                });
    }

    public Mono<Jwt> introspect(String token) {
        log.info("Received introspection request with token: {}", token);

        if (token == null || token.isEmpty()) {
            log.warn("Token is null or empty");
            return Mono.error(new RuntimeException("Token is missing"));
        }

        return securityUtil.checkToken(token)
                .doOnNext(jwt -> log.info("Token is valid for subject: {}", jwt.getSubject()))
                .onErrorResume(e -> {
                    log.error("Token introspection failed: {}", e.getMessage());
                    return Mono.error(new RuntimeException("Token invalid"));
                });
    }

    @Override
    public Mono<ResAccountDTO> getAccount(String username) {
        log.info("Received account request with token: {}", username);

        return userRepository.findById(username)
                .flatMap(user -> {
                    if (user == null) {
                        return Mono.error(new RuntimeException("User not found"));
                    }

                    return roleRepository.findAllByNameIn(user.getRoles())
                            .collectList()
                            .flatMap(roles -> {
                                if (roles.isEmpty()) {
                                    ResAccountDTO dto = userMapper.toResAccountDTO(user, Set.of(), Set.of(), Set.of());
                                    dto.setRolesWithDescription(List.of());
                                    return Mono.just(dto);
                                }

                                Set<String> roleNames = roles.stream()
                                        .map(Role::getName)
                                        .collect(Collectors.toSet());

                                Set<String> descriptionRoles = roles.stream()
                                        .map(Role::getDescription)
                                        .collect(Collectors.toSet());

                                Set<String> permissions = roles.stream()
                                        .flatMap(role -> role.getPermissions().stream())
                                        .collect(Collectors.toSet());

                                List<ResRoleDTO> rolesWithDescription = roles.stream()
                                        .map(role -> ResRoleDTO.builder()
                                                .name(role.getName())
                                                .description(role.getDescription())
                                                .build())
                                        .collect(Collectors.toList());

                                ResAccountDTO dto = userMapper.toResAccountDTO(user, roleNames, permissions,
                                        descriptionRoles);
                                dto.setRolesWithDescription(rolesWithDescription);

                                return Mono.just(dto);
                            });
                })
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
    }

    @Override
    public Mono<Void> signOut(String jti, String sub, Instant exp) {
        log.info("Received signout request: jti={}, sub={}, exp={}", jti, sub, exp);

        if (jti == null || jti.isEmpty() || exp == null) {
            log.warn("Missing jti or expiration");
            return Mono.empty();
        }

        Duration ttl = Duration.between(Instant.now(), exp);
        if (ttl.isNegative() || ttl.isZero()) {
            log.warn("Expiration time is already passed or zero");
            return Mono.empty();
        }

        String key = "logout_blacklist_" + sub + "_" + jti;
        return reactiveRedisTemplate.opsForValue()
                .set(key, "1", ttl)
                .doOnSuccess(ok -> log.info("Blacklisted token for sub={} with jti={}, TTL={}", sub, jti, ttl))
                .doOnError(error -> log.warn("Failed to blacklist token in Redis (Redis may be disabled): {}",
                        error.getMessage()))
                .onErrorResume(error -> {
                    log.warn("Redis unavailable, continuing logout without blacklisting token");
                    return Mono.empty();
                })
                .then();
    }

    @Override
    public Mono<ResSignInDTO> refreshToken(String jti, String sub, Instant exp) {
        log.info("Received refresh token request: jti={}, sub={}, exp={}", jti, sub, exp);

        if (jti == null || jti.isEmpty() || sub == null || sub.isEmpty() || exp == null) {
            log.warn("Missing jti, sub or expiration");
            return Mono.empty();
        }

        Duration ttl = Duration.between(Instant.now(), exp);

        return reactiveRedisTemplate.opsForValue()
                .set("refresh_blacklist_" + sub + "_" + jti, "1", ttl)
                .doOnSuccess(
                        ok -> log.info("Blacklisted old refresh token for sub={} with jti={}, TTL={}", sub, jti, ttl))
                .doOnError(error -> log.warn("Failed to blacklist refresh token in Redis (Redis may be disabled): {}",
                        error.getMessage()))
                .onErrorResume(error -> {
                    // If Redis fails, just log and continue - refresh should still work
                    log.warn("Redis unavailable, continuing refresh without blacklisting old token");
                    return Mono.empty();
                })
                .then(userRepository.findById(sub))
                .flatMap(user -> {
                    if (user == null) {
                        log.warn("User not found for username: {}", sub);
                        return Mono.error(new RuntimeException("User not found"));
                    }

                    return roleRepository.findAllByNameIn(user.getRoles())
                            .collectList()
                            .flatMap(roles -> {
                                if (roles.isEmpty()) {
                                    log.warn("No roles found for user: {}", sub);
                                    return Mono.error(new RuntimeException("Role not found"));
                                }

                                Set<String> roleNames = roles.stream()
                                        .map(Role::getName)
                                        .collect(Collectors.toSet());

                                List<String> permissions = roles.stream()
                                        .flatMap(role -> role.getPermissions().stream())
                                        .collect(Collectors.toList());

                                String accessToken = securityUtil.createAccessToken(user, roleNames, permissions);
                                String refreshToken = securityUtil.createRefreshToken(user, roleNames, permissions);

                                return Mono.just(userMapper.toResSignInDTO(user, roleNames, accessToken, refreshToken));
                            });
                });
    }

    @Override
    public Mono<ResRolesToPermissionsDTO> getRolesToPermissions() {
        Mono<Map<String, Set<String>>> modulesMono = permissionRepository.findAll()
                .collectMultimap(Permission::getModule, Permission::getName)
                .map(map -> map.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                e -> new HashSet<>(e.getValue()))));

        Mono<Set<String>> rolesMono = roleRepository.findAll()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return Mono.zip(modulesMono, rolesMono)
                .map(tuple -> new ResRolesToPermissionsDTO(
                        tuple.getT1(),
                        tuple.getT2()));
    }

    @Override
    public Mono<ResChangePasswordDTO> changePassword(String userId, String currentPassword, String newPassword) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                )))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Current password is incorrect"
                        ));
                    }

                    if (passwordEncoder.matches(newPassword, user.getPassword())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "New password must be different from current password"
                        ));
                    }

                    String encodedPassword = passwordEncoder.encode(newPassword);
                    user.setPassword(encodedPassword);
                    return userRepository.save(user)
                            .then(Mono.just(new ResChangePasswordDTO(true, "Password changed successfully")));
                })
                .onErrorResume(ResponseStatusException.class, e -> 
                        Mono.just(new ResChangePasswordDTO(false, e.getReason()))
                )
                .onErrorResume(e -> 
                        Mono.just(new ResChangePasswordDTO(false, "Failed to change password: " + e.getMessage()))
                );
    }

}
