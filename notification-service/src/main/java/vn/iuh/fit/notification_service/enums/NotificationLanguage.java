package vn.iuh.fit.notification_service.enums;

public enum NotificationLanguage {
    VI("vi"),
    EN("en");

    private final String code;

    NotificationLanguage(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static NotificationLanguage fromCode(String code) {
        for (NotificationLanguage lang : values()) {
            if (lang.code.equalsIgnoreCase(code)) {
                return lang;
            }
        }
        return VI;
    }
}




