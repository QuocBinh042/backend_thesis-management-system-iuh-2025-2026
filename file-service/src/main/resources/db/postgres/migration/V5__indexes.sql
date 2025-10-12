-- ========================
-- 1. INDEXES FOR DOCUMENTS
-- ========================
-- Tìm kiếm theo external_id
CREATE UNIQUE INDEX IF NOT EXISTS idx_documents_external_id
ON documents (external_id);

-- Tìm kiếm theo owner_id
CREATE INDEX IF NOT EXISTS idx_documents_owner_id
ON documents (owner_id);

-- Tìm kiếm theo folder
CREATE INDEX IF NOT EXISTS idx_documents_folder_id
ON documents (folder_id);
CREATE INDEX IF NOT EXISTS idx_folders_parent_id ON folders(parent_id);
CREATE INDEX IF NOT EXISTS idx_folder_hierarchy_ancestor_depth
ON folder_hierarchy (ancestor_id, depth);

CREATE INDEX idx_folder_hierarchy_descendant_depth
ON folder_hierarchy (descendant_id, depth);


-- Tìm kiếm theo trạng thái và visibility
CREATE INDEX IF NOT EXISTS idx_documents_status_visibility
ON documents (status, visibility);

-- Tìm kiếm nhanh theo doc_type
CREATE INDEX IF NOT EXISTS idx_documents_doc_type_id
ON documents (doc_type_id);

-- ========================
-- 2. INDEXES FOR DOCUMENT_VERSIONS
-- ========================
-- Tìm theo document_id
CREATE INDEX IF NOT EXISTS idx_document_versions_document_id
ON document_versions (document_id);

-- Tìm theo object_id
CREATE INDEX IF NOT EXISTS idx_document_versions_object_id
ON document_versions (object_id);

-- Tìm theo lifecycle_state
CREATE INDEX IF NOT EXISTS idx_document_versions_lifecycle_state
ON document_versions (lifecycle_state);

-- ========================
-- 3. INDEXES FOR OBJECTS
-- ========================
-- Tìm theo object_hash
CREATE UNIQUE INDEX IF NOT EXISTS idx_objects_object_hash
ON objects (object_hash);

-- ========================
-- 4. INDEXES FOR PERMISSIONS
-- ========================
-- Tìm theo principal
CREATE INDEX IF NOT EXISTS idx_permissions_principal
ON permissions (principal_type, principal_id);

-- Tìm theo entity
CREATE INDEX IF NOT EXISTS idx_permissions_entity
ON permissions (entity_type, entity_id);

-- ========================
-- 5. INDEXES FOR FOLDERS
-- ========================
-- Tìm theo parent_id
CREATE INDEX IF NOT EXISTS idx_folders_parent_id
ON folders (parent_id);

-- Tìm theo owner_id
CREATE INDEX IF NOT EXISTS idx_folders_owner_id
ON folders (owner_id);

-- ========================
-- 6. INDEXES FOR SHARED_LINKS
-- ========================
-- Tìm theo document_version_id
-- CREATE INDEX IF NOT EXISTS idx_shared_links_document_version_id
-- ON shared_links (document_version_id);

-- Tìm theo token_hash
-- CREATE UNIQUE INDEX IF NOT EXISTS idx_shared_links_token_hash
-- ON shared_links (token_hash);

-- ========================
-- 7. INDEXES FOR AUDIT_LOGS
-- ========================
-- Tìm theo entity
-- CREATE INDEX IF NOT EXISTS idx_audit_logs_entity
-- ON audit_logs (entity_type, entity_id);

-- Tìm theo user
-- CREATE INDEX IF NOT EXISTS idx_audit_logs_performed_by
-- ON audit_logs (performed_by);

-- ========================
-- 8. INDEXES FOR RECENT_ACTIVITY
-- ========================
-- Tìm theo document_id
-- CREATE INDEX IF NOT EXISTS idx_recent_activity_document_id
-- ON recent_activity (document_id);

-- Tìm theo user
-- CREATE INDEX IF NOT EXISTS idx_recent_activity_user_id
-- ON recent_activity (user_id);

-- ========================
-- 9. INDEXES FOR WATERMARKS
-- ========================
-- CREATE INDEX IF NOT EXISTS idx_watermarks_document_id
-- ON watermarks (document_id);

-- ========================
-- 10. INDEXES FOR THUMBNAILS
-- ========================
-- CREATE INDEX IF NOT EXISTS idx_thumbnails_document_version_id
-- ON thumbnails (document_version_id);

-- CREATE INDEX IF NOT EXISTS idx_thumbnails_object_id
-- ON thumbnails (object_id);
