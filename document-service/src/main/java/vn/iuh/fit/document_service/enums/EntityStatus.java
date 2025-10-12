package vn.iuh.fit.document_service.enums;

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
