package vn.fit.iuh.thesis_service.utils;

import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

import java.util.List;

/**
 * Utility class for academic degree operations.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file AcademicDegreeUtil.java
 * @date 7/1/2025 11:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public class AcademicDegreeUtil {

    public static AcademicDegree getHighestDegree(List<String> degreesList) {
        if (degreesList == null || degreesList.isEmpty()) {
            return null;
        }
        if (degreesList.contains("PROFESSOR")) return AcademicDegree.PROFESSOR;
        if (degreesList.contains("ASSOCIATE_PROFESSOR")) return AcademicDegree.ASSOCIATE_PROFESSOR;
        if (degreesList.contains("DOCTOR_OF_SCIENCE")) return AcademicDegree.DOCTOR_OF_SCIENCE;
        if (degreesList.contains("DOCTOR")) return AcademicDegree.DOCTOR;
        if (degreesList.contains("MASTER")) return AcademicDegree.MASTER;
        return null;
    }
}
