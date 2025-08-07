package vn.iuh.fit.identity.mappers;


import org.mapstruct.Mapper;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionAndRoleDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionsDTO;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PermissionMapper.java
 * @date 6/11/2025 2:16 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface PermissionMapper {
    ResGetAllPermissionsDTO.PermissionDTO toPermissionDTO(Permission permission);

    ResGetAllPermissionAndRoleDTO.PermissionDTO toPermissionAndRoleDTO(Permission permission);

}