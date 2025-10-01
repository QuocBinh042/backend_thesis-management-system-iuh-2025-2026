-- ===============================
-- V2: ADD AUDIT COLUMNS TO ALL TABLES
-- ===============================

-- documents
ALTER TABLE documents
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- document_versions
ALTER TABLE document_versions
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- folders
ALTER TABLE folders
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- upload_sessions
ALTER TABLE upload_sessions
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- shared_links
ALTER TABLE shared_links
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- document_types
ALTER TABLE document_types
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- objects
ALTER TABLE objects
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- permissions
ALTER TABLE permissions
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- recent_activity
ALTER TABLE recent_activity
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;

-- audit_logs
ALTER TABLE audit_logs
ADD COLUMN created_at timestamptz,
ADD COLUMN created_by uuid,
ADD COLUMN updated_at timestamptz,
ADD COLUMN updated_by uuid,
ADD COLUMN deleted_at timestamptz,
ADD COLUMN deleted_by uuid;
