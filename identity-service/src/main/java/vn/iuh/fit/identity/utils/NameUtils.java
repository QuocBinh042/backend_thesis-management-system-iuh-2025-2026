package vn.iuh.fit.identity.utils;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class NameUtils {
    
    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    
    public static String extractFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[parts.length - 1];
    }
    
    public static String extractLastName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }
    
    public static String normalizeVietnamese(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }
        
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        normalized = DIACRITICS_PATTERN.matcher(normalized).replaceAll("");
        
        return normalized.toLowerCase().trim();
    }
    
}
