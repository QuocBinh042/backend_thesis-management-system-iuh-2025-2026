package vn.iuh.fit.notification_service.model;

public enum MailTemplateCode {
    GENERIC_NOTIFICATION("mail/generic-notification"),
    FORGOT_PASSWORD_OTP("mail/forgot-password-otp"),
    WELCOME_EMAIL("mail/welcome-email");

    private final String templateLocation;

    MailTemplateCode(String templateLocation) {
        this.templateLocation = templateLocation;
    }

    public String templateLocation() {
        return templateLocation;
    }
}
