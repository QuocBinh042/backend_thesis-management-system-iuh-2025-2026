package vn.iuh.fit.identity.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file User.java
 * @date 5/7/2025 3:45 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "users")
public class User extends Auditable {
    @Id
    private String id;
    @Field(name = "personCode")
    private String username;
    @Field(name = "full_name")
    private String fullName;
    @Field(name = "email")
    private String email;
    @Field(name = "date_of_birth")
    private LocalDate dateOfBirth;
    @Field(name = "gender")
    private Boolean gender;
    @Field(name = "start_date")
    private LocalDate startDate;
    @Field(name = "end_date")
    private LocalDate endDate;
    @Field(name = "program")
    private ProgramEnum program;
    @Field(name = "major")
    private String major;
    @Field(name = "organization")
    private String organization;
    @Field(name = "position")
    private String position;
    @Field(name = "faculty")
    private String faculty;
    @Field(name = "academic_title")
    private String academicTitle;
    @Field(name = "supervisor_quota")
    private Integer supervisorQuota;
    private String password;
    private boolean enabled = false;
    private Set<String> role;
}
