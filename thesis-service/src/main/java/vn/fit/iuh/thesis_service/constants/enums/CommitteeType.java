package vn.fit.iuh.thesis_service.constants.enums;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeType.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public enum CommitteeType {
    // Chung cho MASTER và DOCTORAL
    PROPOSAL_APPROVAL,
    // Chỉ cho MASTER
    DEFENSE,
    
    // Chỉ cho DOCTORAL
    DISSERTATION_COMPONENT_REVIEW,
    EVALUATION_AT_DEPARTMENT_LEVEL,
    EXTERNAL_REVIEW,
    SCHOOL_LEVEL_DEFENSE,

}