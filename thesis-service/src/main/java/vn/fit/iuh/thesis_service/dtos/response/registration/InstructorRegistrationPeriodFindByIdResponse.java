package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodFindByIdResponse.java
 * @date 6/28/2025 2:29 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstructorRegistrationPeriodFindByIdResponse {
    private String id;
    private String name;
    private String cohortId;
    private MasterTrack masterTrack;
    private String majorId;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private List<String> instructorIds;
    private String facultyName;
    private String facultyCode;
    private boolean enabled;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
    private List<String> programNames;
    private PaginationResponse<InstructorInfo> instructors;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InstructorInfo {
        private String id;
        private String fullName;
        private String organization;
        private String position;
        private List<AcademicDegree> degrees;
        private Boolean isInternal;
        private String facultyName;
        private String facultyCode;
    }

}
