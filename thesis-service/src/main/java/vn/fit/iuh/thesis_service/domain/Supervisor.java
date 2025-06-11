package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRepository.java
 * @date 6/10/2025 11:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("supervisors")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Supervisor extends Auditable{
    @Id
    private String id;

    private String userId;

    private List<AcademicDegree> degrees;

    private boolean isInternal;

    private boolean isApproved;

    private String organization;

    private int currentStudentCount;

    private List<String> currentStudentIds;

}
