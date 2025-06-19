package vn.iuh.fit.identity.domain.response;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResCreateUserDto.java
 * @date 6/13/2025 11:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResCreateUserDto {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private String classGroupId;
    private String className;
    private Boolean gender;
    private String cohortId;
    private Long cohortGraduationYear;
    private Long cohortIntakeYear;
    private String facultyId;
    private String facultyName;
    private String majorId;
    private ProgramEnum program;
}
