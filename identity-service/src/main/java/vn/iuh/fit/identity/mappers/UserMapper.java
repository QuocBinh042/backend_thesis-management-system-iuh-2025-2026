package vn.iuh.fit.identity.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateInstructor;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveInstructorsDTO;
import vn.iuh.fit.identity.domain.request.ReqSaveLecturesDTO;
import vn.iuh.fit.identity.domain.response.*;

import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserMapper.java
 * @date 6/4/2025 10:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Mapper(componentModel = "spring")
public interface UserMapper {
        @Mappings({
                        @Mapping(source = "user.id", target = "id"),
                        @Mapping(source = "roles", target = "roles"),
                        @Mapping(source = "accessToken", target = "accessToken"),
                        @Mapping(source = "refreshToken", target = "refreshToken")
        })
        ResSignInDTO toResSignInDTO(User user, Set<String> roles, String accessToken, String refreshToken);

        @Mappings({
                        @Mapping(source = "user.id", target = "id"),
                        @Mapping(source = "roleNames", target = "roles"),
                        @Mapping(source = "permissions", target = "permissions"),
                        @Mapping(source = "descriptionRoles", target = "descriptionRoles"),
                        @Mapping(source = "user.masterTrack", target = "masterTrack"),
        })
        ResAccountDTO toResAccountDTO(User user, Set<String> roleNames, Set<String> permissions,
                        Set<String> descriptionRoles);

        User toUser(ReqCreateUserDto dto);

        ResCreateUserDto toResCreateUserDto(User user);

        ResGetAllStudentDTO toResGetAllStudentDTO(User user);

        ResStudentDTO toResStudentDTO(User user);

        ResFilterUserResponse toResFilterUserResponse(User user);

        User toUserSaveInstructorsDTO(ReqSaveInstructorsDTO dto);

        ResGetAllInstructorsDTO toResGetAllInstructorsDTO(User user);

        ResUserFindByIdDTO toResUserFindByIdDTO(User user);

        ResUserByIdDTO toResUserByIdDTO(User user);

        ResStudentFindByIdDTO toResStudentFindByIdDTO(User user);

        User toUserCreateInstructor(ReqCreateInstructor dto);

        @Mapping(target = "academicDegrees", source = "degrees")
        @Mapping(target = "createdAt", source = "createdAt")
        @Mapping(target = "createdBy", source = "createdBy")
        @Mapping(target = "updatedAt", source = "updatedAt")
        @Mapping(target = "updatedBy", source = "updatedBy")
        ResInstructorByIdDTO toResInstructorByIdDTO(User user);

        User toUserSaveLecturesDTO(ReqSaveLecturesDTO dto);

        ResAssignInstructorRoleToLecturerDTO toResAssignInstructorRoleToLecturerDTO(User user);
}
