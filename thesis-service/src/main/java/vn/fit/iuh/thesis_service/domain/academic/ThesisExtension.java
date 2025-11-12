package vn.fit.iuh.thesis_service.domain.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtension.java
 * @date 11/10/2025 10:15 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "thesis_extensions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThesisExtension {

    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    private StageKey type;

    private ExtensionStatus status;

    private String reason;

    @Field(name = "document_ids")
    private List<String> documentIds;

    private List<ThesisExtensionHistory> histories;
}

