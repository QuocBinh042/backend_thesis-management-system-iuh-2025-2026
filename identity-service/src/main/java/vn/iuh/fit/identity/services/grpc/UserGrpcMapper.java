package vn.iuh.fit.identity.services.grpc;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.iuh.fit.identity.domain.response.ResUserByIdDTO;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.UserSummary;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserGrpcMapper.java
 * @date 7/2/2025 3:09 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Component
public class UserGrpcMapper {

    public FetcherUserByIdResponse toGrpcUserByIdResponse(ResUserByIdDTO dto) {
        FetcherUserByIdResponse.Builder builder = FetcherUserByIdResponse.newBuilder()
                .setId(dto.getId())
                .setUsername(dto.getUsername())
                .setFullName(defaultStr(dto.getFullName()))
                .setEmail(defaultStr(dto.getEmail()))
                .setPhoneNumber(defaultStr(dto.getPhoneNumber()))
                .setEnabled(dto.isEnabled())
                .setFacultyId(defaultStr(dto.getFacultyId()));

        if (dto.getDateOfBirth() != null) {
            builder.setDateOfBirth(dto.getDateOfBirth().toString());
        }
        if (dto.getGender() != null)
            builder.setGender(dto.getGender());
        if (dto.getRoles() != null)
            builder.addAllRoles(dto.getRoles());
        if (dto.getPermissions() != null)
            builder.addAllPermissions(dto.getPermissions());

        // student
        if (dto.getMasterTrack() != null)
            builder.setMasterTrack(dto.getMasterTrack().name());
        builder.setCohortId(defaultStr(dto.getCohortId()));
        builder.setCohortName(defaultStr(dto.getCohortName()));
        builder.setMajorId(defaultStr(dto.getMajorId()));
        builder.setMajorName(defaultStr(dto.getMajorName()));
        builder.setClassGroupId(defaultStr(dto.getClassGroupId()));
        builder.setClassName(defaultStr(dto.getClassName()));
        builder.setThesisWorkDirection(defaultStr(dto.getThesisWorkDirection()));

        builder.setOrganization(defaultStr(dto.getOrganization()));
        builder.setPosition(defaultStr(dto.getPosition()));
        if (dto.getDegrees() != null) {
            builder.addAllDegrees(
                    dto.getDegrees().stream().map(Enum::name).toList());
        }
        if (dto.getIsInternal() != null)
            builder.setIsInternal(dto.getIsInternal());
        if (dto.getIsApproved() != null)
            builder.setIsApproved(dto.getIsApproved());

        if (dto.getMasterStudentCount() != null)
            builder.setMasterStudentCount(dto.getMasterStudentCount());
        if (dto.getDoctoralStudentCount() != null)
            builder.setDoctoralStudentCount(dto.getDoctoralStudentCount());

        return builder.build();
    }

    private String defaultStr(String val) {
        return val == null ? "" : val;
    }

    public UserSummary toUserSummary(ResUserByIdDTO dto) {
        String displayEmail = defaultStr(dto.getEmail());
        String organization = defaultStr(dto.getOrganization());

        return UserSummary.newBuilder()
                .setId(defaultStr(dto.getId()))
                .setUsername(defaultStr(dto.getUsername()))
                .setFullName(defaultStr(dto.getFullName()))
                .setEmail(displayEmail)
                .setEnabled(dto.isEnabled())
                .setOrganization(organization)
                .build();
    }
}