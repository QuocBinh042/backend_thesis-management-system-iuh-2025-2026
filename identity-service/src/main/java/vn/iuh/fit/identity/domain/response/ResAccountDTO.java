package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResAccountDTO.java
 * @date 6/6/2025 3:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResAccountDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Boolean gender;
    private LocalDate startDate;
    private LocalDate endDate;
    private ProgramEnum program;
    private String major;
    private String organization;
    private String position;
    private String faculty;
    private String academicTitle;
    private Integer supervisorQuota;
    private boolean enabled = false;
    private Set<String> roles;
    private Set<String> permissions;
    private Long expiresAt;

}
