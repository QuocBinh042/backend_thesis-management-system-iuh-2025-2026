package vn.iuh.fit.identity.domain.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.AcademicDegree;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqSaveInstructorsDTO.java
 * @date 6/24/2025 1:27 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
public class ReqSaveInstructorsDTO {
    private String username;
    private String fullName;
    private String email;
    private String facultyId;
    private String organization;
    private String position;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private List<AcademicDegree> degrees;
    private Boolean isInternal;
}
