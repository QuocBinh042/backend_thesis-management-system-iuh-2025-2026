package vn.iuh.fit.document_service.enums;

/**
 * Represents the high-level access models that can be granted to a principal
 * on a document object. These closely mirror the conceptual roles used in
 * Google Drive sharing.
 */
public enum AccessRole {
    OWNER,
    EDITOR,
    COMMENTER,
    VIEWER,
    VIEWER_NO_DOWNLOAD,
    CUSTOM
}

