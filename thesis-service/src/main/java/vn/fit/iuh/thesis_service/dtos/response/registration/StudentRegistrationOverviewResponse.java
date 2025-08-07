package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.Builder;
import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.*;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationOverviewResponse.java
 * @date 8/5/2025 8:40 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
public class StudentRegistrationOverviewResponse {
    private boolean registered;
    private RegistrationStatus status;
    private TopicInfo topic;
    private List<SupervisorInfo> supervisors;

    @Data
    @Builder
    public static class TopicInfo {
        private String id;
        private String title;
        private String titleEn;
        private AssignmentStatus status;
    }

    @Data
    @Builder
    public static class SupervisorInfo {
        private String id;
        private List<AcademicDegree> degrees;
        private String fullName;
        private String email;
        private String organization;
        private GuidanceMode mode;
        private AssignmentStatus status;
    }
}
