package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.domain.Auditable;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResGetAllInstructorsDTO.java
 * @date 6/24/2025 3:26 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResGetAllInstructorsDTO extends Auditable {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String facultyId;
    private String organization;
    private String position;
    private List<AcademicDegree> degrees;
    private Boolean isInternal;
    private String facultyName;
    private boolean enabled;
}
