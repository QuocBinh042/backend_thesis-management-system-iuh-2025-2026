package vn.iuh.fit.identity.mappers;


import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import vn.iuh.fit.identity.domain.Role;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionAndRoleDTO;
import vn.iuh.fit.identity.domain.response.ResRoleByIdDTO;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleMapper.java
 * @date 6/11/2025 4:37 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Mapper(componentModel = "spring")
public interface RoleMapper {
    ResGetAllPermissionAndRoleDTO.RoleDTO toRoleDTO(Role role);

    ResRoleByIdDTO toResRoleByIdDTO(Role role);
}
