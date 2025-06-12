package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionAndRoleDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionsDTO;
import vn.iuh.fit.identity.mappers.PermissionMapper;
import vn.iuh.fit.identity.mappers.RoleMapper;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.services.PermissionService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PermissionServiceImpl.java
 * @date 6/11/2025 2:20 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final PermissionMapper permissionMapper;
    private final RoleMapper roleMapper;


    @Override
    public Flux<ResGetAllPermissionsDTO> getAllPermissions() {
        return permissionRepository.findAll()
                .map(permissionMapper::toPermissionDTO)
                .collectList()
                .flatMapMany(permissionDTOs -> {
                    if (permissionDTOs.isEmpty()) {
                        return Flux.empty();
                    }

                    Map<String, List<ResGetAllPermissionsDTO.PermissionDTO>> grouped = permissionDTOs.stream()
                            .collect(Collectors.groupingBy(dto -> dto.getModule().toUpperCase()));

                    return Flux.fromStream(grouped.entrySet().stream()
                            .map(entry -> new ResGetAllPermissionsDTO(entry.getKey(), entry.getValue())));
                });
    }

    @Override
    public Mono<ResGetAllPermissionAndRoleDTO> getAllPermissionsAndRoles() {
        Mono<Map<String, List<ResGetAllPermissionAndRoleDTO.PermissionDTO>>> permissionsGroupedMono = permissionRepository.findAll()
                .map(permissionMapper::toPermissionAndRoleDTO)
                .collectList()
                .map(permissionList -> permissionList.stream()
                        .collect(Collectors.groupingBy(ResGetAllPermissionAndRoleDTO.PermissionDTO::getModule)));

        Mono<List<ResGetAllPermissionAndRoleDTO.RoleDTO>> rolesMono = roleRepository.findAll()
                .map(roleMapper::toRoleDTO)
                .collectList();

        return Mono.zip(permissionsGroupedMono, rolesMono)
                .map(tuple -> {
                    Map<String, List<ResGetAllPermissionAndRoleDTO.PermissionDTO>> permissionsByModule = tuple.getT1();
                    List<ResGetAllPermissionAndRoleDTO.RoleDTO> roles = tuple.getT2();
                    return new ResGetAllPermissionAndRoleDTO(permissionsByModule, roles);
                });
    }


}
