package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionSubmitRequest.java
 * @date 11/10/2025 11:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThesisExtensionSubmitRequest {
    private String studentId;
    private StageKey type;
    private String reason;
    private List<String> documentIds;
}

