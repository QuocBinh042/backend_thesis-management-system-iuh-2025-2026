package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApproval.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "committee_approvals")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CommitteeApproval {
    @Id
    private String id;

    @Field(name = "period_id")
    private String periodId;

    @Field(name = "student_id")
    private String studentId;

    private AssignmentStatus status;

    @Field(name = "approval_type")
    private CommitteeType approvalType;

    @Field(name = "submit_data")
    private List<String> submitData;

    private List<ApprovalHistory> history;

    @CreatedDate
    @Field(name = "created_at")
    private Instant createdAt;
}

