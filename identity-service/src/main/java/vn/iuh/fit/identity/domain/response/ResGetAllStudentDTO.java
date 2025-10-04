package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.MasterTrack;
import vn.iuh.fit.identity.domain.Auditable;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResGetAllStudentDTO.java
 * @date 6/19/2025 3:55 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResGetAllStudentDTO extends Auditable {
    private String id;
    private String username;
    private String role;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Boolean gender;
    private String facultyId;
    private String facultyName;
    private boolean enabled;
    private String cohortId;
    private String cohortName;
    private String classGroupId;
    private String className;
    private String majorId;
    private String majorName;
    private MasterTrack masterTrack;
}
