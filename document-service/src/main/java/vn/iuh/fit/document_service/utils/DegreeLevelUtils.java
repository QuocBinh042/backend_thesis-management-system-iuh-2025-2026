package vn.iuh.fit.document_service.utils;

import vn.iuh.fit.document_service.enums.DegreeLevel;

public class DegreeLevelUtils {

    public static String degreeLevelToStudentRole(DegreeLevel degreeLevel) {
        if (degreeLevel == null) {
            return null;
        }
        return switch (degreeLevel) {
            case MASTER -> "STUDENT_MASTER";
            case DOCTORAL -> "STUDENT_DOCTORAL";
        };
    }

    public static DegreeLevel stringToDegreeLevel(String degreeLevelStr) {
        if (degreeLevelStr == null || degreeLevelStr.trim().isEmpty()) {
            return null;
        }
        try {
            return DegreeLevel.valueOf(degreeLevelStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
















