package vn.iuh.fit.notification_service.model;

public enum MailTemplateCode {
    GENERIC_NOTIFICATION("mail/generic-notification");

    private final String templateLocation;

    MailTemplateCode(String templateLocation) {
        this.templateLocation = templateLocation;
    }

    public String templateLocation() {
        return templateLocation;
    }
}
