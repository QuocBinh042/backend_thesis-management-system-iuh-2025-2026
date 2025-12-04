package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.*;
import lombok.*;
import vn.iuh.fit.identity.constants.MasterTrack;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqCreateUserDto.java
 * @date 6/13/2025 11:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqCreateUserDto {
    @NotNull(message = "Username không được để trống")
    private String username;
    @NotNull(message = "FullName không được để trống")
    private String fullName;
    @NotNull(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;
    @NotNull(message = "Ngày sinh không được để trống")
    private LocalDate dateOfBirth;
    @NotNull(message = "Giới tính không được để trống")
    private Boolean gender;
    private String role;
    private String classGroupId;
    private String cohortId;
    private String facultyId;
    private String majorId;
    private MasterTrack masterTrack;
    private Boolean enabled;
}
