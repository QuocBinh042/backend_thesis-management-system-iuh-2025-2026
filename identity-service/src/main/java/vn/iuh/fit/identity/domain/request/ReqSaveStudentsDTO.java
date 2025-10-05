package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import vn.iuh.fit.identity.constants.MasterTrack;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqSaveStudentsDTO.java
 * @date 6/18/2025 4:46 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqSaveStudentsDTO {
    @NotNull(message = "username không được để trống")
    private String username;
    @NotNull(message = "fullName không được để trống")
    private String fullName;
    @NotNull(message = "email không được để trống")
    @Email(message = "email không hợp lệ")
    private String email;
    @NotNull(message = "dateOfBirth không được để trống")
    private String role;
    private String gender;
    private LocalDate dateOfBirth;
    private String classGroupId;
    private String cohortId;
    private String facultyId;
    private String majorId;
    private MasterTrack masterTrack;
}
