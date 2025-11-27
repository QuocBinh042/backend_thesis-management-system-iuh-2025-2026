package vn.iuh.fit.notification_service.mappers;

import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import vn.iuh.kafka.dto.EmailNotificationMessage;
import vn.iuh.kafka.dto.ForgotPasswordOtpEmailMessage;
import vn.iuh.kafka.dto.WelcomeEmailMessage;

/**
 * MapStruct mapper for converting between email message DTOs.
 * 
 * @author IUH Software Development Team
 * @version 1.0
 */
@Mapper(componentModel = "spring")
public interface EmailMessageMapper {

    /**
     * Converts ForgotPasswordOtpEmailMessage to EmailNotificationMessage.
     */
    @Mapping(target = "to", source = "email")
    @Mapping(target = "subject", constant = "Mã xác thực khôi phục mật khẩu - IPE IUH")
    @Mapping(target = "body", ignore = true)
    @Mapping(target = "senderAlias", constant = "NOREPLY")
    @Mapping(target = "variables", source = ".", qualifiedByName = "forgotPasswordOtpToVariables")
    @Mapping(target = "isHtml", constant = "true")
    EmailNotificationMessage toEmailNotificationMessage(ForgotPasswordOtpEmailMessage source);

    /**
     * Converts WelcomeEmailMessage to EmailNotificationMessage.
     */
    @Mapping(target = "to", source = "email")
    @Mapping(target = "subject", constant = "Chào mừng đến với Hệ thống Quản lý Khóa luận Tốt nghiệp - IPE IUH")
    @Mapping(target = "body", ignore = true)
    @Mapping(target = "senderAlias", constant = "NOREPLY")
    @Mapping(target = "variables", source = ".", qualifiedByName = "welcomeEmailToVariables")
    @Mapping(target = "isHtml", constant = "true")
    EmailNotificationMessage toEmailNotificationMessage(WelcomeEmailMessage source);

    /**
     * Converts Map to WelcomeEmailMessage (for handling deserialized Map payloads).
     * This is a default method because MapStruct cannot directly map from Map.
     */
    default WelcomeEmailMessage mapToWelcomeEmailMessage(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        
        WelcomeEmailMessage.WelcomeEmailMessageBuilder builder = WelcomeEmailMessage.builder();
        
        // Handle both "email" and "to" fields
        if (map.containsKey("email")) {
            builder.email((String) map.get("email"));
        } else if (map.containsKey("to")) {
            builder.email((String) map.get("to"));
        }
        
        builder.recipientName((String) map.get("recipientName"));
        builder.username((String) map.get("username"));
        builder.facultyName((String) map.get("facultyName"));
        builder.facultyCode((String) map.get("facultyCode"));
        builder.cohortName((String) map.get("cohortName"));
        builder.majorName((String) map.get("majorName"));
        builder.majorCode((String) map.get("majorCode"));
        builder.className((String) map.get("className"));
        builder.classCode((String) map.get("classCode"));
        
        if (map.get("timestamp") instanceof java.time.Instant) {
            builder.timestamp((java.time.Instant) map.get("timestamp"));
        } else {
            builder.timestamp(java.time.Instant.now());
        }
        
        return builder.build();
    }

    /**
     * Converts EmailNotificationMessage to WelcomeEmailMessage.
     * Uses default method because MapStruct cannot directly map from Map<String, Object> variables.
     */
    default WelcomeEmailMessage toWelcomeEmailMessage(EmailNotificationMessage source) {
        if (source == null) {
            return null;
        }
        
        Map<String, Object> vars = source.getVariables() != null ? source.getVariables() : new java.util.HashMap<>();
        
        return WelcomeEmailMessage.builder()
            .email(source.getTo())
            .recipientName((String) vars.get("recipientName"))
            .username((String) vars.get("username"))
            .facultyName((String) vars.get("facultyName"))
            .facultyCode((String) vars.get("facultyCode"))
            .cohortName((String) vars.get("cohortName"))
            .majorName((String) vars.get("majorName"))
            .majorCode((String) vars.get("majorCode"))
            .className((String) vars.get("className"))
            .classCode((String) vars.get("classCode"))
            .timestamp(source.getTimestamp() != null ? source.getTimestamp() : java.time.Instant.now())
            .build();
    }

    /**
     * Extracts variables map from ForgotPasswordOtpEmailMessage.
     */
    @Named("forgotPasswordOtpToVariables")
    default Map<String, Object> forgotPasswordOtpToVariables(ForgotPasswordOtpEmailMessage source) {
        Map<String, Object> variables = new java.util.HashMap<>();
        variables.put("otp", source.getOtp());
        if (source.getRecipientName() != null && !source.getRecipientName().isEmpty()) {
            variables.put("recipientName", source.getRecipientName());
        }
        if (source.getUsername() != null && !source.getUsername().isEmpty()) {
            variables.put("username", source.getUsername());
        }
        return variables;
    }

    /**
     * Extracts variables map from WelcomeEmailMessage.
     */
    @Named("welcomeEmailToVariables")
    default Map<String, Object> welcomeEmailToVariables(WelcomeEmailMessage source) {
        Map<String, Object> variables = new java.util.HashMap<>();
        if (source.getRecipientName() != null && !source.getRecipientName().isEmpty()) {
            variables.put("recipientName", source.getRecipientName());
        }
        if (source.getUsername() != null && !source.getUsername().isEmpty()) {
            variables.put("username", source.getUsername());
        }
        if (source.getFacultyName() != null && !source.getFacultyName().isEmpty()) {
            variables.put("facultyName", source.getFacultyName());
        }
        if (source.getFacultyCode() != null && !source.getFacultyCode().isEmpty()) {
            variables.put("facultyCode", source.getFacultyCode());
        }
        if (source.getCohortName() != null && !source.getCohortName().isEmpty()) {
            variables.put("cohortName", source.getCohortName());
        }
        if (source.getMajorName() != null && !source.getMajorName().isEmpty()) {
            variables.put("majorName", source.getMajorName());
        }
        if (source.getMajorCode() != null && !source.getMajorCode().isEmpty()) {
            variables.put("majorCode", source.getMajorCode());
        }
        if (source.getClassName() != null && !source.getClassName().isEmpty()) {
            variables.put("className", source.getClassName());
        }
        if (source.getClassCode() != null && !source.getClassCode().isEmpty()) {
            variables.put("classCode", source.getClassCode());
        }
        return variables;
    }
}

