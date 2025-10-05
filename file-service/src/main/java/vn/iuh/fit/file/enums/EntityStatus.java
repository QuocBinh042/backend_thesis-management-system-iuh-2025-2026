package vn.iuh.fit.file.enums;

import lombok.Getter;

@Getter
public enum EntityStatus {
    ACTIVE,
    INACTIVE,
    DELETED,
    PENDING,
    APPROVED,
    ARCHIVED,
    REJECTED;
}
