package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.request.ReqAssignRolePermisisonDTO;
import vn.iuh.fit.identity.domain.response.ResAssignRolePermisisonDTO;
import vn.iuh.fit.identity.domain.response.ResRoleByIdDTO;
import vn.iuh.fit.identity.domain.response.ResRoleDTO;
import vn.iuh.fit.identity.mappers.RoleMapper;
import reactor.core.publisher.Flux;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.RoleService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleServiceImpl.java
 * @date 6/11/2025 9:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    // TEMPORARILY DISABLED - Redis caching disabled
//    private final RedisTemplate<String, Object> redisTemplate;
    private final RoleMapper roleMapper;

    @Override
    public Mono<Boolean> handleAssignableRoles(List<ReqAssignRolePermisisonDTO> requests) {
        if (requests.isEmpty()) return Mono.just(false);

        String roleId = requests.get(0).getRoleId();

        return permissionRepository.findAll()
                .collectList()
                .flatMap(allPermissions -> {
                    Set<String> validPermissionNames = allPermissions.stream()
                            .map(Permission::getName)
                            .collect(Collectors.toSet());

                    List<ReqAssignRolePermisisonDTO> validRequests = requests.stream()
                            .filter(req -> validPermissionNames.contains(req.getPermissionName()))
                            .toList();

                    if (validRequests.isEmpty()) return Mono.just(false);

                    return roleRepository.findById(roleId)
                            .flatMap(role -> {
                                Set<String> permissions = new HashSet<>(role.getPermissions());

                                validRequests.forEach(req -> {
                                    if (req.isValue()) {
                                        permissions.add(req.getPermissionName());
                                    } else {
                                        permissions.remove(req.getPermissionName());
                                    }
                                });

                                role.setPermissions(permissions);
                                return roleRepository.save(role)
                                        .then(userRepository.findAllByRolesContains(role.getName())
                                                .doOnNext(user -> {
                                                    // TEMPORARILY DISABLED - Redis caching disabled
//                                                    String redisKey = "user:" + user.getId();
//                                                    redisTemplate.delete(redisKey);
                                                })
                                                .then()
                                                .thenReturn(true));
                            })
                            .defaultIfEmpty(false);
                });
    }

    @Override
    public Mono<ResRoleByIdDTO> findById(String roleId) {
        return roleRepository.findById(roleId)
                .map(roleMapper::toResRoleByIdDTO);
    }

    @Override
    public Flux<ResRoleDTO> findAll() {
        return roleRepository.findAll()
                .map(role -> ResRoleDTO.builder()
                        .name(role.getName())
                        .description(role.getDescription())
                        .build());
    }
}
